package com.toltect.hotelplatform.tenant.provisioning.application.pipeline;

public interface TenantProvisioningStep {
    int order();
    void execute(ProvisioningContext context);
    default void compensate(ProvisioningContext context) { }
}
