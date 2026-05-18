package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.AddCustomDomainRequest;
import com.toltect.hotelplatform.platform.core.application.dto.DnsInstructionsDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantDomainDto;
import com.toltect.hotelplatform.platform.core.domain.model.DomainType;
import com.toltect.hotelplatform.platform.core.domain.model.SslStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.DomainVerificationPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.TenantCapabilityPort;
import com.toltect.hotelplatform.platform.core.infrastructure.config.PlatformDomainProperties;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantDomainJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class TenantDomainManagementService {

    private final TenantJpaRepository tenantJpaRepository;
    private final TenantDomainJpaRepository tenantDomainJpaRepository;
    private final DomainVerificationPort domainVerificationPort;
    private final TenantCapabilityPort tenantCapabilityPort;
    private final PlatformDomainProperties domainProperties;

    public TenantDomainManagementService(TenantJpaRepository tenantJpaRepository,
                                         TenantDomainJpaRepository tenantDomainJpaRepository,
                                         DomainVerificationPort domainVerificationPort,
                                         TenantCapabilityPort tenantCapabilityPort,
                                         PlatformDomainProperties domainProperties) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.tenantDomainJpaRepository = tenantDomainJpaRepository;
        this.domainVerificationPort = domainVerificationPort;
        this.tenantCapabilityPort = tenantCapabilityPort;
        this.domainProperties = domainProperties;
    }

    @Transactional(readOnly = true)
    public List<TenantDomainDto> listDomains(UUID tenantId) {
        requireTenantExists(tenantId);
        return tenantDomainJpaRepository.findByTenant_IdOrderByPrimaryDescFqdnAsc(tenantId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public TenantDomainDto addCustomDomain(UUID tenantId, AddCustomDomainRequest request) {
        TenantJpaEntity tenant = requireTenantExists(tenantId);

        if (!tenantCapabilityPort.supportsCustomDomain(tenantId)) {
            throw new IllegalStateException("Custom domains require a Business or Enterprise plan. Current plan does not support this feature.");
        }

        String fqdn = request.fqdn().toLowerCase(Locale.ROOT);

        if (tenantDomainJpaRepository.existsByFqdnIgnoreCase(fqdn)) {
            throw new IllegalArgumentException("Domain already registered: " + fqdn);
        }

        TenantDomainJpaEntity domain = new TenantDomainJpaEntity();
        domain.setId(UUID.randomUUID());
        domain.setTenant(tenant);
        domain.setFqdn(fqdn);
        domain.setDomainType(DomainType.CUSTOM_DOMAIN);
        domain.setPrimary(false);
        domain.setVerified(false);
        domain.setSslStatus(SslStatus.PENDING);
        domain.setVerificationToken(UUID.randomUUID().toString());

        return toDto(tenantDomainJpaRepository.save(domain));
    }

    public TenantDomainDto verifyDomain(UUID tenantId, UUID domainId) {
        TenantDomainJpaEntity domain = requireDomainBelongsToTenant(domainId, tenantId);

        if (domain.getDomainType() == DomainType.SUBDOMAIN) {
            throw new IllegalArgumentException("Platform subdomains do not require verification.");
        }
        if (domain.isVerified()) {
            return toDto(domain);
        }

        DomainVerificationPort.DomainVerificationResult result =
                domainVerificationPort.verify(domain.getFqdn(), domain.getVerificationToken());

        if (!result.verified()) {
            throw new IllegalStateException("Domain verification failed: " + result.reason());
        }

        domain.setVerified(true);
        domain.setSslStatus(SslStatus.ACTIVE);
        return toDto(tenantDomainJpaRepository.save(domain));
    }

    public TenantDomainDto setPrimaryDomain(UUID tenantId, UUID domainId) {
        requireTenantExists(tenantId);
        TenantDomainJpaEntity domain = requireDomainBelongsToTenant(domainId, tenantId);

        if (!domain.isVerified()) {
            throw new IllegalStateException("Cannot set an unverified domain as primary. Please verify the domain first.");
        }

        tenantDomainJpaRepository.clearPrimaryExcept(tenantId, domainId);
        domain.setPrimary(true);
        return toDto(tenantDomainJpaRepository.save(domain));
    }

    public void deleteDomain(UUID tenantId, UUID domainId) {
        requireTenantExists(tenantId);
        TenantDomainJpaEntity domain = requireDomainBelongsToTenant(domainId, tenantId);

        if (domain.getDomainType() == DomainType.SUBDOMAIN) {
            throw new IllegalArgumentException("The platform subdomain cannot be deleted. It is the permanent fallback for this tenant.");
        }

        long totalDomains = tenantDomainJpaRepository.countByTenant_Id(tenantId);
        if (totalDomains <= 1) {
            throw new IllegalStateException("Cannot delete the last active domain of a tenant.");
        }

        if (domain.isPrimary()) {
            // Promote the subdomain back to primary automatically
            tenantDomainJpaRepository.findByTenant_IdOrderByPrimaryDescFqdnAsc(tenantId)
                    .stream()
                    .filter(d -> d.getDomainType() == DomainType.SUBDOMAIN && !d.getId().equals(domainId))
                    .findFirst()
                    .ifPresent(subdomain -> {
                        subdomain.setPrimary(true);
                        tenantDomainJpaRepository.save(subdomain);
                    });
        }

        tenantDomainJpaRepository.delete(domain);
    }

    private TenantJpaEntity requireTenantExists(UUID tenantId) {
        return tenantJpaRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
    }

    private TenantDomainJpaEntity requireDomainBelongsToTenant(UUID domainId, UUID tenantId) {
        return tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Domain " + domainId + " not found for tenant " + tenantId));
    }

    private TenantDomainDto toDto(TenantDomainJpaEntity d) {
        DnsInstructionsDto dns = null;
        if (d.getDomainType() == DomainType.CUSTOM_DOMAIN) {
            dns = new DnsInstructionsDto(
                    d.getFqdn(),
                    domainProperties.getCustomDomainCnameTarget(),
                    domainProperties.getVerificationTxtPrefix() + "." + d.getFqdn(),
                    d.getVerificationToken()
            );
        }
        return new TenantDomainDto(
                d.getId(),
                d.getFqdn(),
                d.getDomainType(),
                d.isPrimary(),
                d.isVerified(),
                d.getSslStatus(),
                d.getDomainType() == DomainType.CUSTOM_DOMAIN ? d.getVerificationToken() : null,
                dns
        );
    }
}
