package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.AddCustomDomainRequest;
import com.toltect.hotelplatform.platform.core.application.dto.TenantDomainDto;
import com.toltect.hotelplatform.platform.core.application.service.TenantDomainManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/tenants/{tenantId}/domains")
public class TenantDomainManagementController {

    private final TenantDomainManagementService domainManagementService;

    public TenantDomainManagementController(TenantDomainManagementService domainManagementService) {
        this.domainManagementService = domainManagementService;
    }

    @GetMapping
    public List<TenantDomainDto> listDomains(@PathVariable UUID tenantId) {
        return domainManagementService.listDomains(tenantId);
    }

    @PostMapping("/custom")
    @ResponseStatus(HttpStatus.CREATED)
    public TenantDomainDto addCustomDomain(@PathVariable UUID tenantId,
                                           @RequestBody @Valid AddCustomDomainRequest request) {
        return domainManagementService.addCustomDomain(tenantId, request);
    }

    @PostMapping("/{domainId}/verify")
    public TenantDomainDto verifyDomain(@PathVariable UUID tenantId,
                                        @PathVariable UUID domainId) {
        return domainManagementService.verifyDomain(tenantId, domainId);
    }

    @PostMapping("/{domainId}/primary")
    public TenantDomainDto setPrimaryDomain(@PathVariable UUID tenantId,
                                            @PathVariable UUID domainId) {
        return domainManagementService.setPrimaryDomain(tenantId, domainId);
    }

    @DeleteMapping("/{domainId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteDomain(@PathVariable UUID tenantId,
                                             @PathVariable UUID domainId) {
        domainManagementService.deleteDomain(tenantId, domainId);
        return ResponseEntity.noContent().build();
    }
}
