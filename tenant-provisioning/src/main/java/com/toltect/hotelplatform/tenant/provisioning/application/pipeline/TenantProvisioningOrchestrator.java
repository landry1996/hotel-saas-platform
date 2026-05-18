package com.toltect.hotelplatform.tenant.provisioning.application.pipeline;

import com.toltect.hotelplatform.tenant.provisioning.application.dto.ProvisionTenantResult;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class TenantProvisioningOrchestrator {

    private final List<TenantProvisioningStep> steps;
    private final TenantProvisioningRollbackManager rollbackManager;

    public TenantProvisioningOrchestrator(List<TenantProvisioningStep> steps,
                                          TenantProvisioningRollbackManager rollbackManager) {
        this.steps = steps.stream().sorted(Comparator.comparingInt(TenantProvisioningStep::order)).toList();
        this.rollbackManager = rollbackManager;
    }

    public ProvisionTenantResult provision(ProvisionTenantRequest request) {
        ProvisioningContext context = new ProvisioningContext(request);
        List<TenantProvisioningStep> executed = new ArrayList<>();
        try {
            for (TenantProvisioningStep step : steps) {
                step.execute(context);
                executed.add(step);
            }
            String customFqdn = context.customDomain() != null ? context.customDomain().getFqdn() : null;
            return new ProvisionTenantResult(
                    context.tenant().getId(),
                    context.tenant().getCode(),
                    context.schemaName(),
                    context.subdomain().getFqdn(),
                    customFqdn,
                    context.owner().getId(),
                    "PROVISIONED"
            );
        } catch (RuntimeException exception) {
            rollbackManager.rollback(context, executed);
            throw exception;
        }
    }
}
