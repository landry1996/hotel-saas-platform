package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.TenantMembershipDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantSummaryDto;
import com.toltect.hotelplatform.platform.core.application.service.PlatformTenantQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/tenants")
public class PlatformTenantQueryController {

    private final PlatformTenantQueryService platformTenantQueryService;

    public PlatformTenantQueryController(PlatformTenantQueryService platformTenantQueryService) {
        this.platformTenantQueryService = platformTenantQueryService;
    }

    @GetMapping
    public List<TenantSummaryDto> list() {
        return platformTenantQueryService.listTenants();
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<TenantSummaryDto> getByCode(@PathVariable String code) {
        return platformTenantQueryService.getTenantByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{tenantId}/memberships")
    public List<TenantMembershipDto> listMemberships(@PathVariable UUID tenantId) {
        return platformTenantQueryService.listMemberships(tenantId);
    }

    @GetMapping("/{tenantId}/memberships/exists")
    public boolean hasMember(@PathVariable UUID tenantId, @RequestParam UUID platformUserId) {
        return platformTenantQueryService.hasMember(tenantId, platformUserId);
    }
}
