package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.TenantBrandingDto;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantBrandingJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantBrandingJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/settings/branding")
public class TenantSettingsBrandingController {

    private final TenantJpaRepository tenantJpaRepository;
    private final TenantBrandingJpaRepository brandingJpaRepository;

    public TenantSettingsBrandingController(TenantJpaRepository tenantJpaRepository,
                                            TenantBrandingJpaRepository brandingJpaRepository) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.brandingJpaRepository = brandingJpaRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<TenantBrandingDto> getBranding() {
        TenantJpaEntity tenant = resolveTenant();
        return brandingJpaRepository.findById(tenant.getId())
                .map(e -> ResponseEntity.ok(toDto(e)))
                .orElseGet(() -> ResponseEntity.ok(emptyDto()));
    }

    @PutMapping
    @Transactional
    public ResponseEntity<TenantBrandingDto> updateBranding(@RequestBody TenantBrandingDto dto) {
        TenantJpaEntity tenant = resolveTenant();
        TenantBrandingJpaEntity entity = brandingJpaRepository.findById(tenant.getId())
                .orElseGet(() -> {
                    TenantBrandingJpaEntity e = new TenantBrandingJpaEntity();
                    e.setTenantId(tenant.getId());
                    e.setTenant(tenant);
                    return e;
                });
        entity.setLogoUrl(dto.logoUrl());
        entity.setLogoMonoUrl(dto.logoMonoUrl());
        entity.setFaviconUrl(dto.faviconUrl());
        entity.setPrimaryColor(dto.primaryColor());
        entity.setSecondaryColor(dto.secondaryColor());
        entity.setAccentColor(dto.accentColor());
        entity.setPublicEmailFromName(dto.publicEmailFromName());
        entity.setHeroImageUrl(dto.heroImageUrl());
        entity.setLoginBackgroundUrl(dto.loginBackgroundUrl());
        return ResponseEntity.ok(toDto(brandingJpaRepository.save(entity)));
    }

    private TenantJpaEntity resolveTenant() {
        String code = TenantContextHolder.getTenantCode();
        return tenantJpaRepository.findByCode(code)
                .orElseThrow(() -> new IllegalStateException("Tenant not resolved: " + code));
    }

    private TenantBrandingDto toDto(TenantBrandingJpaEntity e) {
        return new TenantBrandingDto(
                e.getLogoUrl(), e.getLogoMonoUrl(), e.getFaviconUrl(),
                e.getPrimaryColor(), e.getSecondaryColor(), e.getAccentColor(),
                e.getPublicEmailFromName(), e.getHeroImageUrl(), e.getLoginBackgroundUrl()
        );
    }

    private TenantBrandingDto emptyDto() {
        return new TenantBrandingDto(null, null, null, null, null, null, null, null, null);
    }
}
