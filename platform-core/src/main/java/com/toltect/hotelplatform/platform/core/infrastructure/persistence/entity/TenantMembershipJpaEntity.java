package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tenant_membership", schema = "platform", uniqueConstraints = {
        @UniqueConstraint(name = "uk_platform_tenant_membership", columnNames = {"tenant_id", "platform_user_id"})
})
public class TenantMembershipJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantJpaEntity tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "platform_user_id", nullable = false)
    private PlatformUserJpaEntity platformUser;

    @Column(name = "role_code", nullable = false, length = 50)
    private String roleCode;

    @Column(name = "is_owner", nullable = false)
    private boolean owner;

    @Column(name = "is_default", nullable = false)
    private boolean defaultMembership;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TenantJpaEntity getTenant() { return tenant; }
    public void setTenant(TenantJpaEntity tenant) { this.tenant = tenant; }
    public PlatformUserJpaEntity getPlatformUser() { return platformUser; }
    public void setPlatformUser(PlatformUserJpaEntity platformUser) { this.platformUser = platformUser; }
    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public boolean isOwner() { return owner; }
    public void setOwner(boolean owner) { this.owner = owner; }
    public boolean isDefaultMembership() { return defaultMembership; }
    public void setDefaultMembership(boolean defaultMembership) { this.defaultMembership = defaultMembership; }
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
}
