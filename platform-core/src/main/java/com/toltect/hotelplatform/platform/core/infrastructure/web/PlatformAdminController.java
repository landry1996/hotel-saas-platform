package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.TenantAdminSummaryDto;
import com.toltect.hotelplatform.platform.core.application.service.PlatformAdminTenantService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/admin/tenants")
public class PlatformAdminController {

    private final PlatformAdminTenantService tenantService;

    public PlatformAdminController(PlatformAdminTenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT','PLATFORM_BILLING_ADMIN','PLATFORM_SECURITY_AUDITOR')")
    public ResponseEntity<List<TenantAdminSummaryDto>> listTenants() {
        return ResponseEntity.ok(tenantService.listAllTenants());
    }

    @GetMapping("/{tenantId}")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT','PLATFORM_BILLING_ADMIN','PLATFORM_SECURITY_AUDITOR')")
    public ResponseEntity<TenantAdminSummaryDto> getTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(tenantService.getTenantById(tenantId));
    }

    @PutMapping("/{tenantId}/suspend")
    @PreAuthorize("hasRole('PLATFORM_SUPER_ADMIN')")
    public ResponseEntity<TenantAdminSummaryDto> suspendTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(tenantService.suspendTenant(tenantId));
    }
}
