package com.wallet.ledger.dto;

import com.wallet.ledger.enums.LedgerAccountStatus;
import com.wallet.ledger.enums.LedgerAccountType;
import java.time.LocalDateTime;

public class LedgerAccountResponse {
    private Long id;
    private Long externalWalletId;
    private LedgerAccountType accountType;
    private String currency;
    private LedgerAccountStatus status;
    private LocalDateTime createdAt;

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
}
