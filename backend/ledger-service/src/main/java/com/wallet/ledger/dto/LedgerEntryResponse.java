package com.wallet.ledger.dto;

import com.wallet.ledger.enums.LedgerEntryType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LedgerEntryResponse {
    private Long id;
    private Long journalEntryId;
    private Long ledgerAccountId;
    private Long externalWalletId;
    private LedgerEntryType entryType;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getJournalEntryId() { return journalEntryId; }
    public void setJournalEntryId(Long journalEntryId) { this.journalEntryId = journalEntryId; }
    public Long getLedgerAccountId() { return ledgerAccountId; }
    public void setLedgerAccountId(Long ledgerAccountId) { this.ledgerAccountId = ledgerAccountId; }
    public Long getExternalWalletId() { return externalWalletId; }
    public void setExternalWalletId(Long externalWalletId) { this.externalWalletId = externalWalletId; }
    public LedgerEntryType getEntryType() { return entryType; }
    public void setEntryType(LedgerEntryType entryType) { this.entryType = entryType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
