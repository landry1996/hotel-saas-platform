package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.ProvisioningLogDto;
import com.toltect.hotelplatform.platform.core.application.service.ProvisioningLogQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/tenants/{tenantId}/provisioning-logs")
public class ProvisioningLogController {

    private final ProvisioningLogQueryService queryService;

    public ProvisioningLogController(ProvisioningLogQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<ProvisioningLogDto> list(@PathVariable UUID tenantId) {
        return queryService.findByTenant(tenantId);
    }
}
