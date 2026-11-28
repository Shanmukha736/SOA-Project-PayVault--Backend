package com.wallet.ledger.repository;

import com.wallet.ledger.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
    Optional<JournalEntry> findByTransactionId(String transactionId);
    Optional<JournalEntry> findByIdempotencyKey(String idempotencyKey);
}
