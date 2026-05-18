package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.DnsInstructionsDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantDomainDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantMembershipDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantSummaryDto;
import com.toltect.hotelplatform.platform.core.domain.model.DomainType;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantBrandingJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantMembershipJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PlatformTenantQueryService {

    private final TenantJpaRepository tenantJpaRepository;
    private final TenantMembershipJpaRepository tenantMembershipJpaRepository;

    public PlatformTenantQueryService(TenantJpaRepository tenantJpaRepository,
                                      TenantMembershipJpaRepository tenantMembershipJpaRepository) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.tenantMembershipJpaRepository = tenantMembershipJpaRepository;
    }

    public Optional<TenantSummaryDto> getTenantByCode(String code) {
        return tenantJpaRepository.findWithDomainsByCode(code).map(this::toDto);
    }

    public List<TenantSummaryDto> listTenants() {
        return tenantJpaRepository.findAll().stream()
                .sorted(Comparator.comparing(TenantJpaEntity::getCode))
                .map(this::toDto)
                .toList();
    }

    public boolean hasMember(UUID tenantId, UUID platformUserId) {
        return tenantMembershipJpaRepository.existsByTenant_IdAndPlatformUser_Id(tenantId, platformUserId);
    }

    public List<TenantMembershipDto> listMemberships(UUID tenantId) {
        return tenantMembershipJpaRepository.findByTenant_Id(tenantId).stream()
                .map(this::toMembershipDto)
                .toList();
    }

    private TenantMembershipDto toMembershipDto(TenantMembershipJpaEntity m) {
        return new TenantMembershipDto(
                m.getId(),
                m.getPlatformUser().getId(),
                m.getPlatformUser().getFirstName(),
                m.getPlatformUser().getLastName(),
                m.getPlatformUser().getEmail(),
                m.getRoleCode(),
                m.isOwner(),
                m.isDefaultMembership(),
                m.getStatus()
        );
    }

    private TenantDomainDto toDomainDto(TenantDomainJpaEntity d) {
        return new TenantDomainDto(
                d.getId(),
                d.getFqdn(),
                d.getDomainType(),
                d.isPrimary(),
                d.isVerified(),
                d.getSslStatus(),
                d.getDomainType() == DomainType.CUSTOM_DOMAIN ? d.getVerificationToken() : null,
                null
        );
    }

    private TenantSummaryDto toDto(TenantJpaEntity tenant) {
        List<TenantDomainDto> domains = tenant.getDomains().stream()
                .sorted(Comparator.comparing(TenantDomainJpaEntity::getFqdn))
                .map(this::toDomainDto)
                .toList();
        TenantBrandingJpaEntity branding = tenant.getBranding();
        return new TenantSummaryDto(
                tenant.getId(),
                tenant.getCode(),
                tenant.getSchemaName(),
                tenant.getLegalName(),
                tenant.getPublicName(),
                tenant.getStatus(),
                tenant.getTimezone(),
                tenant.getLocale(),
                tenant.getCurrencyCode(),
                domains,
                branding != null ? branding.getLogoUrl() : null,
                branding != null ? branding.getLogoMonoUrl() : null,
                branding != null ? branding.getFaviconUrl() : null,
                branding != null ? branding.getPrimaryColor() : null,
                branding != null ? branding.getSecondaryColor() : null,
                branding != null ? branding.getAccentColor() : null,
                branding != null ? branding.getPublicEmailFromName() : null,
                branding != null ? branding.getHeroImageUrl() : null,
                branding != null ? branding.getLoginBackgroundUrl() : null
        );
    }
}
