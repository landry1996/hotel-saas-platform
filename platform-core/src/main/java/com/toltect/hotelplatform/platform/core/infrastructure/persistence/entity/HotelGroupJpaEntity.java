package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "hotel_group", schema = "platform",
        uniqueConstraints = @UniqueConstraint(name = "uk_hotel_group_code", columnNames = "code"))
public class HotelGroupJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "hq_country_code", nullable = false, length = 2)
    private String hqCountryCode;

    @Column(nullable = false, length = 20)
    private String status;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHqCountryCode() { return hqCountryCode; }
    public void setHqCountryCode(String hqCountryCode) { this.hqCountryCode = hqCountryCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
