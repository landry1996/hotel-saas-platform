package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "tenant", schema = "platform", uniqueConstraints = {
        @UniqueConstraint(name = "uk_platform_tenant_code", columnNames = "code"),
        @UniqueConstraint(name = "uk_platform_tenant_schema_name", columnNames = "schema_name")
})
public class TenantJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(name = "schema_name", nullable = false, length = 63)
    private String schemaName;

    @Column(name = "legal_name", nullable = false, length = 180)
    private String legalName;

    @Column(name = "public_name", nullable = false, length = 180)
    private String publicName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status;

    @Column(nullable = false, length = 80)
    private String timezone;

    @Column(nullable = false, length = 20)
    private String locale;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "group_id")
    private UUID groupId;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TenantDomainJpaEntity> domains = new LinkedHashSet<>();

    @OneToOne(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private TenantBrandingJpaEntity branding;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }
    public String getLegalName() { return legalName; }
    public void setLegalName(String legalName) { this.legalName = legalName; }
    public String getPublicName() { return publicName; }
    public void setPublicName(String publicName) { this.publicName = publicName; }
    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public Set<TenantDomainJpaEntity> getDomains() { return domains; }
    public void setDomains(Set<TenantDomainJpaEntity> domains) { this.domains = domains; }
    public TenantBrandingJpaEntity getBranding() { return branding; }
    public void setBranding(TenantBrandingJpaEntity branding) { this.branding = branding; }
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
}
