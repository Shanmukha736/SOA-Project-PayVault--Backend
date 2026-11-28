package com.wallet.ledger.service;

import com.wallet.ledger.dto.ReconciliationResponse;
import com.wallet.ledger.entity.JournalEntry;
import com.wallet.ledger.entity.LedgerEntry;
import com.wallet.ledger.enums.JournalStatus;
import com.wallet.ledger.enums.LedgerEntryType;
import com.wallet.ledger.repository.JournalEntryRepository;
import com.wallet.ledger.repository.LedgerEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReconciliationService {
    private final JournalEntryRepository journalRepository;
    private final LedgerEntryRepository entryRepository;

    public ReconciliationService(JournalEntryRepository journalRepository,
                                 LedgerEntryRepository entryRepository) {
        this.journalRepository = journalRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly = true)
    public ReconciliationResponse reconcile() {
        BigDecimal totalDebits = entryRepository.totalDebits();
        BigDecimal totalCredits = entryRepository.totalCredits();
        ReconciliationResponse response = new ReconciliationResponse();
        response.setTotalDebits(totalDebits);
        response.setTotalCredits(totalCredits);
        response.setBalanced(totalDebits.compareTo(totalCredits) == 0);

        for (JournalEntry journal : journalRepository.findAll()) {
            if (journal.getStatus() == JournalStatus.FAILED) continue;
            BigDecimal debits = BigDecimal.ZERO;
            BigDecimal credits = BigDecimal.ZERO;
            for (LedgerEntry entry : journal.getLedgerEntries()) {
                if (entry.getEntryType() == LedgerEntryType.DEBIT) debits = debits.add(entry.getAmount());
                if (entry.getEntryType() == LedgerEntryType.CREDIT) credits = credits.add(entry.getAmount());
            }
            if (debits.compareTo(credits) != 0) {
                response.getDiscrepancies().add("Unbalanced journal: " + journal.getTransactionId());
            }
        }
        if (totalDebits.compareTo(totalCredits) != 0) {
            response.getDiscrepancies().add("Global debit-credit imbalance");
        }
        return response;
    }
}
