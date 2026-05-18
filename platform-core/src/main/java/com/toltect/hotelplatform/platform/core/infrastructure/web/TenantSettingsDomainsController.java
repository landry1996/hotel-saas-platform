package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.AddCustomDomainRequest;
import com.toltect.hotelplatform.platform.core.application.dto.TenantDomainDto;
import com.toltect.hotelplatform.platform.core.application.service.TenantDomainManagementService;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant/settings/domains")
public class TenantSettingsDomainsController {

    private final TenantDomainManagementService domainService;
    private final TenantJpaRepository tenantJpaRepository;

    public TenantSettingsDomainsController(TenantDomainManagementService domainService,
                                           TenantJpaRepository tenantJpaRepository) {
        this.domainService = domainService;
        this.tenantJpaRepository = tenantJpaRepository;
    }

    @GetMapping
    public List<TenantDomainDto> listDomains() {
        return domainService.listDomains(resolveTenantId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TenantDomainDto addCustomDomain(@RequestBody @Valid AddCustomDomainRequest request) {
        return domainService.addCustomDomain(resolveTenantId(), request);
    }

    @PostMapping("/{domainId}/verify")
    public TenantDomainDto verifyDomain(@PathVariable UUID domainId) {
        return domainService.verifyDomain(resolveTenantId(), domainId);
    }

    @PostMapping("/{domainId}/primary")
    public TenantDomainDto setPrimaryDomain(@PathVariable UUID domainId) {
        return domainService.setPrimaryDomain(resolveTenantId(), domainId);
    }

    @DeleteMapping("/{domainId}")
    public ResponseEntity<Void> deleteDomain(@PathVariable UUID domainId) {
        domainService.deleteDomain(resolveTenantId(), domainId);
        return ResponseEntity.noContent().build();
    }

    private UUID resolveTenantId() {
        String code = TenantContextHolder.getTenantCode();
        return tenantJpaRepository.findByCode(code)
                .map(t -> t.getId())
                .orElseThrow(() -> new IllegalStateException("Tenant not resolved: " + code));
    }
}
