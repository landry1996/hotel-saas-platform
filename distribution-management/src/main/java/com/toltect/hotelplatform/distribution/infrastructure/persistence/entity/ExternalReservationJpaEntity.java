package com.toltect.hotelplatform.distribution.infrastructure.persistence.entity;

import com.toltect.hotelplatform.distribution.domain.model.ExternalReservationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "external_reservation",
        uniqueConstraints = @UniqueConstraint(name = "uk_ext_res_channel_ref",
                columnNames = {"channel_id", "external_ref"}))
public class ExternalReservationJpaEntity {

    @Id private UUID id;
    @Column(name = "channel_id", nullable = false) private UUID channelId;
    @Column(name = "external_ref", nullable = false) private String externalRef;
    @Column(name = "room_type_code") private String roomTypeCode;
    @Column(name = "guest_first_name") private String guestFirstName;
    @Column(name = "guest_last_name") private String guestLastName;
    @Column(name = "guest_email") private String guestEmail;
    @Column(name = "check_in") private LocalDate checkIn;
    @Column(name = "check_out") private LocalDate checkOut;
    @Column(name = "total_amount", precision = 12, scale = 2) private BigDecimal totalAmount;
    @Column(length = 3) private String currency;
    @Column(name = "commission_amount", precision = 12, scale = 2) private BigDecimal commissionAmount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ExternalReservationStatus status;
    @Column(name = "imported_at") private OffsetDateTime importedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getExternalRef() { return externalRef; } public void setExternalRef(String externalRef) { this.externalRef = externalRef; }
    public String getRoomTypeCode() { return roomTypeCode; } public void setRoomTypeCode(String roomTypeCode) { this.roomTypeCode = roomTypeCode; }
    public String getGuestFirstName() { return guestFirstName; } public void setGuestFirstName(String guestFirstName) { this.guestFirstName = guestFirstName; }
    public String getGuestLastName() { return guestLastName; } public void setGuestLastName(String guestLastName) { this.guestLastName = guestLastName; }
    public String getGuestEmail() { return guestEmail; } public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
    public LocalDate getCheckIn() { return checkIn; } public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; } public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getCommissionAmount() { return commissionAmount; } public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }
    public ExternalReservationStatus getStatus() { return status; } public void setStatus(ExternalReservationStatus status) { this.status = status; }
    public OffsetDateTime getImportedAt() { return importedAt; } public void setImportedAt(OffsetDateTime importedAt) { this.importedAt = importedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
