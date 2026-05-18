package com.toltect.hotelplatform.tenant.provisioning.application.pipeline;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;

public class ProvisioningContext {
    private final ProvisionTenantRequest request;
    private String schemaName;
    private TenantJpaEntity tenant;
    private TenantDomainJpaEntity subdomain;
    private TenantDomainJpaEntity customDomain;
    private PlatformUserJpaEntity owner;
    private TenantMembershipJpaEntity membership;

    public ProvisioningContext(ProvisionTenantRequest request) { this.request = request; }

    public ProvisionTenantRequest request() { return request; }
    public String schemaName() { return schemaName; }
    public void schemaName(String schemaName) { this.schemaName = schemaName; }
    public TenantJpaEntity tenant() { return tenant; }
    public void tenant(TenantJpaEntity tenant) { this.tenant = tenant; }

    // The auto-generated platform subdomain (always present)
    public TenantDomainJpaEntity subdomain() { return subdomain; }
    public void subdomain(TenantDomainJpaEntity subdomain) { this.subdomain = subdomain; }

    // The optional custom domain provided by the tenant owner
    public TenantDomainJpaEntity customDomain() { return customDomain; }
    public void customDomain(TenantDomainJpaEntity customDomain) { this.customDomain = customDomain; }

    // Backward-compat accessor — returns the primary domain entity (subdomain if no custom)
    public TenantDomainJpaEntity domain() { return subdomain; }
    public void domain(TenantDomainJpaEntity domain) { this.subdomain = domain; }

    public PlatformUserJpaEntity owner() { return owner; }
    public void owner(PlatformUserJpaEntity owner) { this.owner = owner; }
    public TenantMembershipJpaEntity membership() { return membership; }
    public void membership(TenantMembershipJpaEntity membership) { this.membership = membership; }
}
