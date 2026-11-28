package com.wallet.ledger.dto;

import com.wallet.ledger.enums.JournalStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JournalEntryResponse {
    private Long id;
    private String transactionId;
    private String idempotencyKey;
    private String description;
    private JournalStatus status;
    private LocalDateTime createdAt;
    private List<LedgerEntryResponse> entries = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public JournalStatus getStatus() { return status; }
    public void setStatus(JournalStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<LedgerEntryResponse> getEntries() { return entries; }
    public void setEntries(List<LedgerEntryResponse> entries) { this.entries = entries; }
}
