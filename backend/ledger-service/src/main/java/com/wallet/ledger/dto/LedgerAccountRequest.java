package com.wallet.ledger.dto;

import com.wallet.ledger.enums.LedgerAccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LedgerAccountRequest {
    @NotNull
    private Long externalWalletId;
    private LedgerAccountType accountType = LedgerAccountType.CUSTOMER_WALLET;
    @NotBlank @Size(min = 3, max = 3)
    private String currency;

    public Long getExternalWalletId() { return externalWalletId; }
    public void setExternalWalletId(Long externalWalletId) { this.externalWalletId = externalWalletId; }
    public LedgerAccountType getAccountType() { return accountType; }
    public void setAccountType(LedgerAccountType accountType) { this.accountType = accountType; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
