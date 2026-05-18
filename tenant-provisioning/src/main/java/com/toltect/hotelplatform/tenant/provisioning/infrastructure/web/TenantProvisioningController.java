package com.toltect.hotelplatform.tenant.provisioning.infrastructure.web;

import com.toltect.hotelplatform.tenant.provisioning.application.dto.ProvisionTenantResult;
import com.toltect.hotelplatform.tenant.provisioning.application.service.TenantProvisioningService;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/platform/provisioning/tenants")
public class TenantProvisioningController {
    private final TenantProvisioningService tenantProvisioningService;
    public TenantProvisioningController(TenantProvisioningService tenantProvisioningService) { this.tenantProvisioningService = tenantProvisioningService; }
    @PostMapping
    public ResponseEntity<ProvisionTenantResult> provision(@Valid @RequestBody ProvisionTenantRequest request) {
        return ResponseEntity.ok(tenantProvisioningService.provisionTenant(request));
    }
}
