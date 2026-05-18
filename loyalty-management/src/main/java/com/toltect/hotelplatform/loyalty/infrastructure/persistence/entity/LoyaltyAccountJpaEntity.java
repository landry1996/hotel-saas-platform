package com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity;

import com.toltect.hotelplatform.loyalty.domain.model.LoyaltyTier;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loyalty_account")
public class LoyaltyAccountJpaEntity {
    @Id private UUID id;
    @Column(name = "guest_id", nullable = false, unique = true) private UUID guestId;
    @Column(name = "member_number", nullable = false, unique = true) private String memberNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private LoyaltyTier tier;
    @Column(name = "points_balance", nullable = false) private int pointsBalance;
    @Column(nullable = false) private OffsetDateTime createdAt;
    @Column(nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getGuestId() { return guestId; } public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public String getMemberNumber() { return memberNumber; } public void setMemberNumber(String memberNumber) { this.memberNumber = memberNumber; }
    public LoyaltyTier getTier() { return tier; } public void setTier(LoyaltyTier tier) { this.tier = tier; }
    public int getPointsBalance() { return pointsBalance; } public void setPointsBalance(int pointsBalance) { this.pointsBalance = pointsBalance; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
