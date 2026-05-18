package com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity;

import com.toltect.hotelplatform.loyalty.domain.model.PointsTransactionType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "points_transaction")
public class PointsTransactionJpaEntity {
    @Id private UUID id;
    @Column(name = "account_id", nullable = false) private UUID accountId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PointsTransactionType type;
    @Column(nullable = false) private int points;
    @Column(name = "reference_id") private String referenceId;
    private String description;
    @Column(name = "transacted_at", nullable = false) private OffsetDateTime transactedAt;
    @Column(nullable = false) private OffsetDateTime createdAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getAccountId() { return accountId; } public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public PointsTransactionType getType() { return type; } public void setType(PointsTransactionType type) { this.type = type; }
    public int getPoints() { return points; } public void setPoints(int points) { this.points = points; }
    public String getReferenceId() { return referenceId; } public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public OffsetDateTime getTransactedAt() { return transactedAt; } public void setTransactedAt(OffsetDateTime transactedAt) { this.transactedAt = transactedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
