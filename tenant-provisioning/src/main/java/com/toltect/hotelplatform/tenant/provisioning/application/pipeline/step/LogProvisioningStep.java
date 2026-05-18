package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.ProvisioningLogJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.ProvisioningLogJpaRepository;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class LogProvisioningStep implements TenantProvisioningStep {
    private final ProvisioningLogJpaRepository provisioningLogJpaRepository;
    public LogProvisioningStep(ProvisioningLogJpaRepository provisioningLogJpaRepository) { this.provisioningLogJpaRepository = provisioningLogJpaRepository; }
    @Override public int order() { return 60; }

    @Override
    public void execute(ProvisioningContext context) {
        ProvisioningLogJpaEntity log = new ProvisioningLogJpaEntity();
        log.setId(UUID.randomUUID());
        log.setTenant(context.tenant());
        log.setOperationType("PROVISION_TENANT");
        log.setStatus("SUCCESS");
        log.setExecutedAt(OffsetDateTime.now());
        String customFqdn = context.customDomain() != null ? context.customDomain().getFqdn() : null;
        log.setDetailsJson(String.format(
                "{\"schema\":\"%s\",\"subdomain\":\"%s\",\"customDomain\":\"%s\"}",
                context.schemaName(), context.subdomain().getFqdn(), customFqdn));
        provisioningLogJpaRepository.save(log);
    }
}
