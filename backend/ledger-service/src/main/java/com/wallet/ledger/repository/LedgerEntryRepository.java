package com.wallet.ledger.repository;

import com.wallet.ledger.entity.LedgerEntry;
import com.wallet.ledger.entity.LedgerAccount;
import com.wallet.ledger.enums.LedgerEntryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByLedgerAccount(LedgerAccount account);
    List<LedgerEntry> findAllByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(e.amount), 0) from LedgerEntry e where e.ledgerAccount = :account and e.entryType = :type")
    BigDecimal sumByAccountAndType(@Param("account") LedgerAccount account,
                                   @Param("type") LedgerEntryType type);

    @Query("select coalesce(sum(e.amount), 0) from LedgerEntry e where e.entryType = 'DEBIT'")
    BigDecimal totalDebits();

    @Query("select coalesce(sum(e.amount), 0) from LedgerEntry e where e.entryType = 'CREDIT'")
    BigDecimal totalCredits();
}
