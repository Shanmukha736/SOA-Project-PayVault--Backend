package com.wallet.ledger.entity;

import com.wallet.ledger.enums.LedgerAccountStatus;
import com.wallet.ledger.enums.LedgerAccountType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ledger_accounts",
        uniqueConstraints = @UniqueConstraint(name = "uk_ledger_wallet", columnNames = "external_wallet_id"),
        indexes = @Index(name = "idx_ledger_account_status", columnList = "status"))
public class LedgerAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_wallet_id", nullable = false)
    private Long externalWalletId;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 30)
    private LedgerAccountType accountType = LedgerAccountType.CUSTOMER_WALLET;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LedgerAccountStatus status = LedgerAccountStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public LedgerAccount() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getExternalWalletId() { return externalWalletId; }
    public void setExternalWalletId(Long externalWalletId) { this.externalWalletId = externalWalletId; }
    public LedgerAccountType getAccountType() { return accountType; }
    public void setAccountType(LedgerAccountType accountType) { this.accountType = accountType; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public LedgerAccountStatus getStatus() { return status; }
    public void setStatus(LedgerAccountStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Long getVersion() { return version; }
}
