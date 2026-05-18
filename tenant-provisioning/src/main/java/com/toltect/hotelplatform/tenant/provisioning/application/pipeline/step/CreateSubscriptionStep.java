package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.platform.core.application.service.SubscriptionApplicationService;
import com.toltect.hotelplatform.platform.core.domain.model.SaasPlan;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import org.springframework.stereotype.Component;

@Component
public class CreateSubscriptionStep implements TenantProvisioningStep {

    private final SubscriptionApplicationService subscriptionService;

    public CreateSubscriptionStep(SubscriptionApplicationService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @Override
    public int order() { return 50; }

    @Override
    public void execute(ProvisioningContext context) {
        subscriptionService.createTrialSubscription(context.tenant().getId(), SaasPlan.STARTER);
    }

    @Override
    public void compensate(ProvisioningContext context) {
        // subscription is cascade-deleted with the tenant
    }
}
