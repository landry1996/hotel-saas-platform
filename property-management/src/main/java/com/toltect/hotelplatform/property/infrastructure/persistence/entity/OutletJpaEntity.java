package com.toltect.hotelplatform.property.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformAuditableEntity;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "outlet", schema = "platform")
public class OutletJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "outlet_type", nullable = false, length = 30)
    private String outletType;

    @Column
    private Integer capacity;

    @Column(nullable = false, length = 20)
    private String status;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getPropertyId() { return propertyId; }
    public void setPropertyId(UUID propertyId) { this.propertyId = propertyId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOutletType() { return outletType; }
    public void setOutletType(String outletType) { this.outletType = outletType; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
