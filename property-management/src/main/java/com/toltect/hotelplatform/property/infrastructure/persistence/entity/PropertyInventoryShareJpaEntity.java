package com.toltect.hotelplatform.property.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformAuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "property_inventory_share", schema = "platform")
public class PropertyInventoryShareJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "source_property_id", nullable = false)
    private UUID sourcePropertyId;

    @Column(name = "target_property_id", nullable = false)
    private UUID targetPropertyId;

    @Column(name = "room_type_code", nullable = false, length = 60)
    private String roomTypeCode;

    @Column(nullable = false)
    private int allotment;

    @Column(name = "share_type", nullable = false, length = 30)
    private String shareType;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getSourcePropertyId() { return sourcePropertyId; }
    public void setSourcePropertyId(UUID sourcePropertyId) { this.sourcePropertyId = sourcePropertyId; }
    public UUID getTargetPropertyId() { return targetPropertyId; }
    public void setTargetPropertyId(UUID targetPropertyId) { this.targetPropertyId = targetPropertyId; }
    public String getRoomTypeCode() { return roomTypeCode; }
    public void setRoomTypeCode(String roomTypeCode) { this.roomTypeCode = roomTypeCode; }
    public int getAllotment() { return allotment; }
    public void setAllotment(int allotment) { this.allotment = allotment; }
    public String getShareType() { return shareType; }
    public void setShareType(String shareType) { this.shareType = shareType; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
}
