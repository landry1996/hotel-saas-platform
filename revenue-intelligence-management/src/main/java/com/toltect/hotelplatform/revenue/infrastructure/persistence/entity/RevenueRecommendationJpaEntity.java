package com.toltect.hotelplatform.revenue.infrastructure.persistence.entity;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;
import com.toltect.hotelplatform.revenue.domain.model.RecommendationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "revenue_recommendation",
        indexes = {
                @Index(name = "idx_rr_room_type_date", columnList = "room_type_id, target_date")
        })
public class RevenueRecommendationJpaEntity {

    @Id private UUID id;
    @Column(name = "room_type_id", nullable = false) private UUID roomTypeId;
    @Column(name = "target_date", nullable = false) private LocalDate targetDate;
    @Column(name = "base_rate", nullable = false, precision = 10, scale = 2) private BigDecimal baseRate;
    @Column(name = "recommended_rate", nullable = false, precision = 10, scale = 2) private BigDecimal recommendedRate;
    @Column(name = "yield_multiplier", nullable = false, precision = 8, scale = 4) private BigDecimal yieldMultiplier;
    @Enumerated(EnumType.STRING) @Column(name = "demand_level", nullable = false, length = 10) private DemandLevel demandLevel;
    @Column(name = "predicted_occupancy_rate", nullable = false) private double predictedOccupancyRate;
    @Column(name = "rationale", length = 500) private String rationale;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private RecommendationStatus status;
    @Column(name = "generated_at", nullable = false) private OffsetDateTime generatedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getRoomTypeId() { return roomTypeId; } public void setRoomTypeId(UUID roomTypeId) { this.roomTypeId = roomTypeId; }
    public LocalDate getTargetDate() { return targetDate; } public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public BigDecimal getBaseRate() { return baseRate; } public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }
    public BigDecimal getRecommendedRate() { return recommendedRate; } public void setRecommendedRate(BigDecimal recommendedRate) { this.recommendedRate = recommendedRate; }
    public BigDecimal getYieldMultiplier() { return yieldMultiplier; } public void setYieldMultiplier(BigDecimal yieldMultiplier) { this.yieldMultiplier = yieldMultiplier; }
    public DemandLevel getDemandLevel() { return demandLevel; } public void setDemandLevel(DemandLevel demandLevel) { this.demandLevel = demandLevel; }
    public double getPredictedOccupancyRate() { return predictedOccupancyRate; } public void setPredictedOccupancyRate(double predictedOccupancyRate) { this.predictedOccupancyRate = predictedOccupancyRate; }
    public String getRationale() { return rationale; } public void setRationale(String rationale) { this.rationale = rationale; }
    public RecommendationStatus getStatus() { return status; } public void setStatus(RecommendationStatus status) { this.status = status; }
    public OffsetDateTime getGeneratedAt() { return generatedAt; } public void setGeneratedAt(OffsetDateTime generatedAt) { this.generatedAt = generatedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
