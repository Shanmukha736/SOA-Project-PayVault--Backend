package com.wallet.ledger.service;

import com.wallet.ledger.dto.JournalEntryResponse;
import com.wallet.ledger.dto.LedgerReversalRequest;
import com.wallet.ledger.entity.*;
import com.wallet.ledger.enums.JournalStatus;
import com.wallet.ledger.enums.LedgerEntryType;
import com.wallet.ledger.exception.LedgerConflictException;
import com.wallet.ledger.exception.LedgerValidationException;
import com.wallet.ledger.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LedgerReversalService {
    private final JournalEntryRepository journalRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final IdempotencyRecordRepository idempotencyRepository;
    private final LedgerPostingService postingService;

    public LedgerReversalService(JournalEntryRepository journalRepository,
                                 LedgerEntryRepository ledgerEntryRepository,
                                 IdempotencyRecordRepository idempotencyRepository,
                                 LedgerPostingService postingService) {
        this.journalRepository = journalRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.postingService = postingService;
    }

    @Transactional
    public JournalEntryResponse reverse(LedgerReversalRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) {
            throw new LedgerValidationException("Original transaction ID is required");
        }
        if (request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank()) {
            throw new LedgerValidationException("Idempotency key is required");
        }
        var idempotency = idempotencyRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (idempotency.isPresent()) {
            String canonical = request.getTransactionId() + "|" +
                    (request.getDescription() == null ? "" : request.getDescription());
            if (!canonical.equals(idempotency.get().getRequestHash())) {
                throw new LedgerConflictException("Idempotency key reused with a different reversal");
            }
            JournalEntry existing = journalRepository.findByIdempotencyKey(request.getIdempotencyKey())
                    .orElseThrow(() -> new LedgerConflictException("Reversal idempotency record is incomplete"));
            return postingService.toResponse(existing);
        }

        JournalEntry original = journalRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new LedgerValidationException("Original transaction not found"));
        if (original.getStatus() == JournalStatus.REVERSED) {
            throw new LedgerConflictException("Transaction has already been reversed");
        }

        LocalDateTime now = LocalDateTime.now();
        JournalEntry reversal = new JournalEntry();
        reversal.setTransactionId(request.getTransactionId() + ":REVERSAL:" + request.getIdempotencyKey());
        reversal.setIdempotencyKey(request.getIdempotencyKey());
        reversal.setDescription(request.getDescription() == null
                ? "Reversal of " + request.getTransactionId()
                : request.getDescription());
        reversal.setStatus(JournalStatus.POSTED);
        reversal.setCreatedAt(now);
        reversal = journalRepository.save(reversal);

        for (LedgerEntry source : original.getLedgerEntries()) {
            LedgerEntry opposite = new LedgerEntry();
            opposite.setJournalEntry(reversal);
            opposite.setLedgerAccount(source.getLedgerAccount());
            opposite.setEntryType(source.getEntryType() == LedgerEntryType.DEBIT
                    ? LedgerEntryType.CREDIT
                    : LedgerEntryType.DEBIT);
            opposite.setAmount(source.getAmount());
            opposite.setCurrency(source.getCurrency());
            opposite.setCreatedAt(now);
            ledgerEntryRepository.save(opposite);
            reversal.getLedgerEntries().add(opposite);
        }

        original.setStatus(JournalStatus.REVERSED);
        journalRepository.save(original);
        idempotencyRepository.save(new IdempotencyRecord(
                request.getIdempotencyKey(),
                request.getTransactionId() + "|" +
                        (request.getDescription() == null ? "" : request.getDescription()),
                reversal.getId().toString()));
        return postingService.toResponse(reversal);
    }
}
