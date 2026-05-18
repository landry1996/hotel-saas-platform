package com.toltect.hotelplatform.tenant.provisioning.application.pipeline;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class TenantProvisioningRollbackManager {
    public void rollback(ProvisioningContext context, List<TenantProvisioningStep> executedSteps) {
        Collections.reverse(executedSteps);
        for (TenantProvisioningStep step : executedSteps) {
            try { step.compensate(context); } catch (Exception ignored) { }
        }
    }
}
