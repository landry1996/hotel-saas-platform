package com.toltect.hotelplatform.tenant.provisioning.application.service;

import com.toltect.hotelplatform.tenant.provisioning.application.dto.ProvisionTenantResult;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningOrchestrator;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;
import org.springframework.stereotype.Service;

@Service
public class TenantProvisioningService {
    private final TenantProvisioningOrchestrator tenantProvisioningOrchestrator;
    public TenantProvisioningService(TenantProvisioningOrchestrator tenantProvisioningOrchestrator) { this.tenantProvisioningOrchestrator = tenantProvisioningOrchestrator; }
    public ProvisionTenantResult provisionTenant(ProvisionTenantRequest request) {
        return tenantProvisioningOrchestrator.provision(request);
    }
}
