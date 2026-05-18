package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.TenantBillingAdminDto;
import com.toltect.hotelplatform.platform.core.application.service.PlatformAdminTenantService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/admin/billing")
public class PlatformBillingAdminController {

    private final PlatformAdminTenantService tenantService;

    public PlatformBillingAdminController(PlatformAdminTenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_BILLING_ADMIN')")
    public ResponseEntity<List<TenantBillingAdminDto>> billingOverview() {
        return ResponseEntity.ok(tenantService.listBillingOverview());
    }
}
