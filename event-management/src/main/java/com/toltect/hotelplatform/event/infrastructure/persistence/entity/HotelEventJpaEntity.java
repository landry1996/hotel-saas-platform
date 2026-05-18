package com.toltect.hotelplatform.event.infrastructure.persistence.entity;

import com.toltect.hotelplatform.event.domain.model.HotelEventStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "hotel_event")
public class HotelEventJpaEntity {
    @Id private UUID id;
    @Column(nullable = false) private String name;
    private String description;
    @Column(nullable = false) private String venue;
    @Column(name = "max_capacity", nullable = false) private int maxCapacity;
    @Column(name = "price_per_person", nullable = false, precision = 10, scale = 2) private BigDecimal pricePerPerson;
    @Column(nullable = false, length = 3) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private HotelEventStatus status;
    @Column(name = "start_at", nullable = false) private OffsetDateTime startAt;
    @Column(name = "end_at", nullable = false) private OffsetDateTime endAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getVenue() { return venue; } public void setVenue(String venue) { this.venue = venue; }
    public int getMaxCapacity() { return maxCapacity; } public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public BigDecimal getPricePerPerson() { return pricePerPerson; } public void setPricePerPerson(BigDecimal pricePerPerson) { this.pricePerPerson = pricePerPerson; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public HotelEventStatus getStatus() { return status; } public void setStatus(HotelEventStatus status) { this.status = status; }
    public OffsetDateTime getStartAt() { return startAt; } public void setStartAt(OffsetDateTime startAt) { this.startAt = startAt; }
    public OffsetDateTime getEndAt() { return endAt; } public void setEndAt(OffsetDateTime endAt) { this.endAt = endAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
