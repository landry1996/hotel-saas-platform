package com.toltect.hotelplatform.distribution.infrastructure.persistence.entity;

import com.toltect.hotelplatform.distribution.domain.model.ChannelType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "distribution_channel")
public class DistributionChannelJpaEntity {
    @Id private UUID id;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ChannelType type;
    @Column(name = "external_code") private String externalCode;
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public ChannelType getType() { return type; } public void setType(ChannelType type) { this.type = type; }
    public String getExternalCode() { return externalCode; } public void setExternalCode(String externalCode) { this.externalCode = externalCode; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
