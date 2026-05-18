package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.DomainType;
import com.toltect.hotelplatform.platform.core.domain.model.SslStatus;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tenant_domain", schema = "platform", uniqueConstraints = {
        @UniqueConstraint(name = "uk_platform_tenant_domain_fqdn", columnNames = "fqdn")
})
public class TenantDomainJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantJpaEntity tenant;

    @Column(nullable = false, length = 255)
    private String fqdn;

    @Enumerated(EnumType.STRING)
    @Column(name = "domain_type", nullable = false, length = 20)
    private DomainType domainType;

    @Column(name = "is_primary", nullable = false)
    private boolean primary;

    @Column(name = "is_verified", nullable = false)
    private boolean verified;

    @Enumerated(EnumType.STRING)
    @Column(name = "ssl_status", nullable = false, length = 20)
    private SslStatus sslStatus;

    @Column(name = "verification_token", length = 120)
    private String verificationToken;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TenantJpaEntity getTenant() { return tenant; }
    public void setTenant(TenantJpaEntity tenant) { this.tenant = tenant; }
    public String getFqdn() { return fqdn; }
    public void setFqdn(String fqdn) { this.fqdn = fqdn; }
    public DomainType getDomainType() { return domainType; }
    public void setDomainType(DomainType domainType) { this.domainType = domainType; }
    public boolean isPrimary() { return primary; }
    public void setPrimary(boolean primary) { this.primary = primary; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public SslStatus getSslStatus() { return sslStatus; }
    public void setSslStatus(SslStatus sslStatus) { this.sslStatus = sslStatus; }
    public String getVerificationToken() { return verificationToken; }
    public void setVerificationToken(String verificationToken) { this.verificationToken = verificationToken; }
}
