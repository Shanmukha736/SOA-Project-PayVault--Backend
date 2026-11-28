package com.wallet.ledger.repository;

import com.wallet.ledger.entity.LedgerAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {
    Optional<LedgerAccount> findByExternalWalletId(Long externalWalletId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from LedgerAccount a where a.externalWalletId = :walletId")
    Optional<LedgerAccount> findByExternalWalletIdForUpdate(@Param("walletId") Long walletId);
}
