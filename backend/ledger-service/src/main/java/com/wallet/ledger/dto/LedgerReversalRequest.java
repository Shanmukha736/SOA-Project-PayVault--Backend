package com.wallet.ledger.dto;

import jakarta.validation.constraints.NotBlank;

public class LedgerReversalRequest {
    @NotBlank
    private String transactionId;
    @NotBlank
    private String idempotencyKey;
    private String description;

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
