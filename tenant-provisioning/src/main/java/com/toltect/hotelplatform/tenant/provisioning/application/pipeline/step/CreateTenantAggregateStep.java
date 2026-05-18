package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.platform.core.domain.model.*;
import com.toltect.hotelplatform.platform.core.infrastructure.config.PlatformDomainProperties;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.*;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.*;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class CreateTenantAggregateStep implements TenantProvisioningStep {

    private final TenantJpaRepository tenantJpaRepository;
    private final TenantDomainJpaRepository tenantDomainJpaRepository;
    private final PlatformDomainProperties domainProperties;

    public CreateTenantAggregateStep(TenantJpaRepository tenantJpaRepository,
                                     TenantDomainJpaRepository tenantDomainJpaRepository,
                                     PlatformDomainProperties domainProperties) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.tenantDomainJpaRepository = tenantDomainJpaRepository;
        this.domainProperties = domainProperties;
    }

    @Override
    public int order() { return 30; }

    @Override
    public void execute(ProvisioningContext context) {
        TenantJpaEntity tenant = new TenantJpaEntity();
        tenant.setId(UUID.randomUUID());
        tenant.setCode(context.request().tenantCode());
        tenant.setSchemaName(context.schemaName());
        tenant.setLegalName(context.request().legalName());
        tenant.setPublicName(context.request().publicName());
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setTimezone(orDefault(context.request().timezone(), "Indian/Mauritius"));
        tenant.setLocale(orDefault(context.request().locale(), "fr-MU"));
        tenant.setCurrencyCode(orDefault(context.request().currencyCode(), "MUR"));
        tenant = tenantJpaRepository.save(tenant);

        // Auto-generate platform subdomain — always created, primary=true, verified=true
        TenantDomainJpaEntity subdomain = buildSubdomain(tenant, context.request().tenantCode());
        subdomain = tenantDomainJpaRepository.save(subdomain);
        context.subdomain(subdomain);

        // Optional custom domain — created only if provided, never primary until verified
        if (context.request().hasCustomDomain()) {
            TenantDomainJpaEntity customDomain = buildCustomDomain(
                    tenant, context.request().primaryDomain().toLowerCase(Locale.ROOT));
            customDomain = tenantDomainJpaRepository.save(customDomain);
            context.customDomain(customDomain);
        }

        tenant.setDomains(new LinkedHashSet<>(
                context.request().hasCustomDomain()
                        ? List.of(subdomain, context.customDomain())
                        : List.of(subdomain)
        ));

        TenantBrandingJpaEntity branding = new TenantBrandingJpaEntity();
        branding.setTenant(tenant);
        branding.setPublicEmailFromName(context.request().publicName());
        branding.setLogoUrl(context.request().logoUrl());
        branding.setLogoMonoUrl(context.request().logoMonoUrl());
        branding.setFaviconUrl(context.request().faviconUrl());
        branding.setPrimaryColor(context.request().primaryColor());
        branding.setSecondaryColor(context.request().secondaryColor());
        branding.setAccentColor(context.request().accentColor());
        branding.setHeroImageUrl(context.request().heroImageUrl());
        branding.setLoginBackgroundUrl(context.request().loginBackgroundUrl());
        tenant.setBranding(branding);
        tenantJpaRepository.save(tenant);

        context.tenant(tenant);
    }

    @Override
    public void compensate(ProvisioningContext context) {
        if (context.tenant() != null) tenantJpaRepository.delete(context.tenant());
    }

    private TenantDomainJpaEntity buildSubdomain(TenantJpaEntity tenant, String tenantCode) {
        String normalized = tenantCode.toLowerCase(Locale.ROOT).replace('_', '-');
        String fqdn = normalized + "." + domainProperties.getBaseDomain();

        TenantDomainJpaEntity subdomain = new TenantDomainJpaEntity();
        subdomain.setId(UUID.randomUUID());
        subdomain.setTenant(tenant);
        subdomain.setFqdn(fqdn);
        subdomain.setDomainType(DomainType.SUBDOMAIN);
        subdomain.setPrimary(true);
        subdomain.setVerified(true);
        subdomain.setSslStatus(SslStatus.ACTIVE);
        subdomain.setVerificationToken(null);
        return subdomain;
    }

    private TenantDomainJpaEntity buildCustomDomain(TenantJpaEntity tenant, String fqdn) {
        TenantDomainJpaEntity customDomain = new TenantDomainJpaEntity();
        customDomain.setId(UUID.randomUUID());
        customDomain.setTenant(tenant);
        customDomain.setFqdn(fqdn);
        customDomain.setDomainType(DomainType.CUSTOM_DOMAIN);
        customDomain.setPrimary(false);
        customDomain.setVerified(false);
        customDomain.setSslStatus(SslStatus.PENDING);
        customDomain.setVerificationToken(UUID.randomUUID().toString());
        return customDomain;
    }

    private String orDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
