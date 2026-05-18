package com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity;

import com.toltect.hotelplatform.restaurant.domain.model.DiningReservationStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "dining_reservation")
public class DiningReservationJpaEntity {
    @Id private UUID id;
    @Column(name = "table_id", nullable = false) private UUID tableId;
    @Column(name = "guest_id", nullable = false) private UUID guestId;
    @Column(name = "party_size", nullable = false) private int partySize;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private DiningReservationStatus status;
    @Column(name = "reserved_at", nullable = false) private OffsetDateTime reservedAt;
    @Column(name = "special_requests") private String specialRequests;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getTableId() { return tableId; } public void setTableId(UUID tableId) { this.tableId = tableId; }
    public UUID getGuestId() { return guestId; } public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public int getPartySize() { return partySize; } public void setPartySize(int partySize) { this.partySize = partySize; }
    public DiningReservationStatus getStatus() { return status; } public void setStatus(DiningReservationStatus status) { this.status = status; }
    public OffsetDateTime getReservedAt() { return reservedAt; } public void setReservedAt(OffsetDateTime reservedAt) { this.reservedAt = reservedAt; }
    public String getSpecialRequests() { return specialRequests; } public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
