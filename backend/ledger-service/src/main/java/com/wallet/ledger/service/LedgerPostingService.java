package com.wallet.ledger.service;

import com.wallet.ledger.dto.*;
import com.wallet.ledger.entity.*;
import com.wallet.ledger.enums.*;
import com.wallet.ledger.exception.LedgerConflictException;
import com.wallet.ledger.exception.LedgerValidationException;
import com.wallet.ledger.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class LedgerPostingService {
    private final LedgerAccountRepository accountRepository;
    private final JournalEntryRepository journalRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final IdempotencyRecordRepository idempotencyRepository;

    public LedgerPostingService(LedgerAccountRepository accountRepository,
                                JournalEntryRepository journalRepository,
                                LedgerEntryRepository ledgerEntryRepository,
                                IdempotencyRecordRepository idempotencyRepository) {
        this.accountRepository = accountRepository;
        this.journalRepository = journalRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.idempotencyRepository = idempotencyRepository;
    }

    @Transactional
    public JournalEntryResponse post(LedgerTransactionRequest request) {
        validate(request);
        String hash = hash(request);
        var existingIdempotency = idempotencyRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingIdempotency.isPresent()) {
            if (!existingIdempotency.get().getRequestHash().equals(hash)) {
                throw new LedgerConflictException("Idempotency key reused with a different request");
            }
            JournalEntry existing = journalRepository.findByIdempotencyKey(request.getIdempotencyKey())
                    .orElseThrow(() -> new LedgerConflictException("Idempotency record exists without a journal"));
            return toResponse(existing);
        }

        var existingTransaction = journalRepository.findByTransactionId(request.getTransactionId());
        if (existingTransaction.isPresent()) {
            throw new LedgerConflictException("Transaction reference already posted");
        }

        LedgerAccount sender = accountRepository.findByExternalWalletIdForUpdate(request.getSenderWalletId())
                .orElseGet(() -> createAccount(request.getSenderWalletId(), request.getCurrency()));
        LedgerAccount receiver = accountRepository.findByExternalWalletIdForUpdate(request.getReceiverWalletId())
                .orElseGet(() -> createAccount(request.getReceiverWalletId(), request.getCurrency()));

        validateAccount(sender, request.getCurrency());
        validateAccount(receiver, request.getCurrency());

        BigDecimal credits = ledgerEntryRepository.sumByAccountAndType(sender, LedgerEntryType.CREDIT);
        BigDecimal debits = ledgerEntryRepository.sumByAccountAndType(sender, LedgerEntryType.DEBIT);
        if (credits.subtract(debits).compareTo(request.getAmount()) < 0) {
            throw new LedgerValidationException("Insufficient ledger balance");
        }

        LocalDateTime now = LocalDateTime.now();
        JournalEntry journal = new JournalEntry();
        journal.setTransactionId(request.getTransactionId());
        journal.setIdempotencyKey(request.getIdempotencyKey());
        journal.setDescription(request.getDescription());
        journal.setStatus(JournalStatus.POSTED);
        journal.setCreatedAt(now);
        JournalEntry savedJournal = journalRepository.save(journal);

        LedgerEntry debit = createEntry(savedJournal, sender, LedgerEntryType.DEBIT, request.getAmount(), request.getCurrency(), now);
        LedgerEntry credit = createEntry(savedJournal, receiver, LedgerEntryType.CREDIT, request.getAmount(), request.getCurrency(), now);
        ledgerEntryRepository.save(debit);
        ledgerEntryRepository.save(credit);

        IdempotencyRecord record = new IdempotencyRecord(
                request.getIdempotencyKey(), hash, savedJournal.getId().toString());
        idempotencyRepository.save(record);

        savedJournal.getLedgerEntries().clear();
        savedJournal.getLedgerEntries().add(debit);
        savedJournal.getLedgerEntries().add(credit);
        return toResponse(savedJournal);
    }

    private LedgerAccount createAccount(Long walletId, String currency) {
        LedgerAccount account = new LedgerAccount();
        account.setExternalWalletId(walletId);
        account.setAccountType(LedgerAccountType.CUSTOMER_WALLET);
        account.setCurrency(currency);
        account.setStatus(LedgerAccountStatus.ACTIVE);
        LocalDateTime now = LocalDateTime.now();
        account.setCreatedAt(now);
        account.setUpdatedAt(now);
        return accountRepository.save(account);
    }

    private void validate(LedgerTransactionRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) {
            throw new LedgerValidationException("Transaction ID is required");
        }
        if (request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank()) {
            throw new LedgerValidationException("Idempotency key is required");
        }
        if (request.getSenderWalletId() == null || request.getReceiverWalletId() == null) {
            throw new LedgerValidationException("Sender and receiver wallet IDs are required");
        }
        if (request.getSenderWalletId().equals(request.getReceiverWalletId())) {
            throw new LedgerValidationException("Sender and receiver accounts must be different");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new LedgerValidationException("Amount must be greater than zero");
        }
        if (request.getAmount().scale() > 2) {
            throw new LedgerValidationException("Amount may have no more than two decimal places");
        }
        if (request.getCurrency() == null || request.getCurrency().trim().length() != 3) {
            throw new LedgerValidationException("A three-letter currency code is required");
        }
        request.setCurrency(request.getCurrency().trim().toUpperCase(Locale.ROOT));
    }

    private void validateAccount(LedgerAccount account, String currency) {
        if (account.getStatus() != LedgerAccountStatus.ACTIVE) {
            throw new LedgerValidationException("Ledger account is inactive: " + account.getExternalWalletId());
        }
        if (!account.getCurrency().equalsIgnoreCase(currency)) {
            throw new LedgerValidationException("Currency mismatch for wallet: " + account.getExternalWalletId());
        }
    }

    private LedgerEntry createEntry(JournalEntry journal, LedgerAccount account, LedgerEntryType type,
                                    BigDecimal amount, String currency, LocalDateTime now) {
        LedgerEntry entry = new LedgerEntry();
        entry.setJournalEntry(journal);
        entry.setLedgerAccount(account);
        entry.setEntryType(type);
        entry.setAmount(amount);
        entry.setCurrency(currency);
        entry.setCreatedAt(now);
        return entry;
    }

    public JournalEntryResponse toResponse(JournalEntry journal) {
        JournalEntryResponse response = new JournalEntryResponse();
        response.setId(journal.getId());
        response.setTransactionId(journal.getTransactionId());
        response.setIdempotencyKey(journal.getIdempotencyKey());
        response.setDescription(journal.getDescription());
        response.setStatus(journal.getStatus());
        response.setCreatedAt(journal.getCreatedAt());
        if (journal.getLedgerEntries() != null) {
            for (LedgerEntry entry : journal.getLedgerEntries()) {
                LedgerEntryResponse item = new LedgerEntryResponse();
                item.setId(entry.getId());
                item.setJournalEntryId(journal.getId());
                item.setLedgerAccountId(entry.getLedgerAccount().getId());
                item.setExternalWalletId(entry.getLedgerAccount().getExternalWalletId());
                item.setEntryType(entry.getEntryType());
                item.setAmount(entry.getAmount());
                item.setCurrency(entry.getCurrency());
                item.setCreatedAt(entry.getCreatedAt());
                response.getEntries().add(item);
            }
        }
        return response;
    }

    private String hash(LedgerTransactionRequest request) {
        String canonical = String.join("|",
                request.getTransactionId(), request.getSenderWalletId().toString(),
                request.getReceiverWalletId().toString(), request.getAmount().toPlainString(),
                request.getCurrency(), request.getDescription() == null ? "" : request.getDescription());
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : bytes) hex.append(String.format("%02x", value));
            return hex.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash ledger request", exception);
        }
    }

    @Transactional(readOnly = true)
    public JournalEntryResponse getByTransactionId(String transactionId) {
        JournalEntry journal = journalRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new LedgerValidationException("Journal transaction not found: " + transactionId));
        return toResponse(journal);
    }

    @Transactional(readOnly = true)
    public JournalEntryResponse getById(Long id) {
        JournalEntry journal = journalRepository.findById(id)
                .orElseThrow(() -> new LedgerValidationException("Journal transaction not found: " + id));
        return toResponse(journal);
    }
}
