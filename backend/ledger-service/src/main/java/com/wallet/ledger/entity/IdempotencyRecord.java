package com.wallet.ledger.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ledger_idempotency",
        uniqueConstraints = @UniqueConstraint(name = "uk_ledger_idempotency_key", columnNames = "idempotency_key"))
public class IdempotencyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 255)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "response_reference", nullable = false, length = 255)
    private String responseReference;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public IdempotencyRecord() {}
    public IdempotencyRecord(String idempotencyKey, String requestHash, String responseReference) {
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.responseReference = responseReference;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestHash() { return requestHash; }
    public String getResponseReference() { return responseReference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
