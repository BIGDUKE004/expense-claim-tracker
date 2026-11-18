package com.elijah.expenseclaims.data.models;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_trail")
public class AuditTrail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "claim_id", nullable = false)
    private Long claimId;

    @Column(nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AuditTrail() {
    }

    public AuditTrail(String eventType, Long claimId, String payload) {
        this.eventType = eventType;
        this.claimId = claimId;
        this.payload = payload;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventType() { return eventType; }
    public Long getClaimId() { return claimId; }
    public String getPayload() { return payload; }
    public Instant getCreatedAt() { return createdAt; }
}