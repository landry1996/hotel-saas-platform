package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.platform.core.infrastructure.config.PlatformDomainProperties;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantDomainJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import com.toltect.hotelplatform.tenant.provisioning.application.strategy.SchemaNameStrategy;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ValidateTenantProvisioningStep implements TenantProvisioningStep {

    private final TenantJpaRepository tenantJpaRepository;
    private final TenantDomainJpaRepository tenantDomainJpaRepository;
    private final SchemaNameStrategy schemaNameStrategy;
    private final PlatformDomainProperties domainProperties;

    public ValidateTenantProvisioningStep(TenantJpaRepository tenantJpaRepository,
                                          TenantDomainJpaRepository tenantDomainJpaRepository,
                                          SchemaNameStrategy schemaNameStrategy,
                                          PlatformDomainProperties domainProperties) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.tenantDomainJpaRepository = tenantDomainJpaRepository;
        this.schemaNameStrategy = schemaNameStrategy;
        this.domainProperties = domainProperties;
    }

    @Override
    public int order() { return 10; }

    @Override
    public void execute(ProvisioningContext context) {
        String tenantCode = context.request().tenantCode();
        String schemaName = schemaNameStrategy.buildSchemaName(tenantCode);
        context.schemaName(schemaName);

        if (tenantJpaRepository.existsByCode(tenantCode)) {
            throw new IllegalArgumentException("Tenant code already exists: " + tenantCode);
        }
        if (tenantJpaRepository.existsBySchemaName(schemaName)) {
            throw new IllegalArgumentException("Tenant schema already exists: " + schemaName);
        }

        // Validate auto-generated subdomain availability
        String subdomainFqdn = buildSubdomainFqdn(tenantCode);
        if (tenantDomainJpaRepository.existsByFqdnIgnoreCase(subdomainFqdn)) {
            throw new IllegalArgumentException("Generated subdomain already exists: " + subdomainFqdn);
        }

        // Validate optional custom domain only if provided
        if (context.request().hasCustomDomain()) {
            String customDomain = context.request().primaryDomain().toLowerCase(Locale.ROOT);
            if (tenantDomainJpaRepository.existsByFqdnIgnoreCase(customDomain)) {
                throw new IllegalArgumentException("Custom domain already registered: " + customDomain);
            }
        }
    }

    private String buildSubdomainFqdn(String tenantCode) {
        // Normalize: replace underscores with hyphens, lowercase
        String normalized = tenantCode.toLowerCase(Locale.ROOT).replace('_', '-');
        return normalized + "." + domainProperties.getBaseDomain();
    }
}
