package com.wallet.ledger.dto;

import java.math.BigDecimal;

public class LedgerBalanceResponse {
    private Long ledgerAccountId;
    private Long externalWalletId;
    private BigDecimal balance;
    private String currency;

    public Long getLedgerAccountId() { return ledgerAccountId; }
    public void setLedgerAccountId(Long ledgerAccountId) { this.ledgerAccountId = ledgerAccountId; }
    public Long getExternalWalletId() { return externalWalletId; }
    public void setExternalWalletId(Long externalWalletId) { this.externalWalletId = externalWalletId; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
