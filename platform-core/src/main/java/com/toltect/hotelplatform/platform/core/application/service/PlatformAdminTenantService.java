package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.TenantAdminSummaryDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantBillingAdminDto;
import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantMembershipJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantSubscriptionJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PlatformAdminTenantService {

    private final TenantJpaRepository tenantRepository;
    private final TenantMembershipJpaRepository membershipRepository;
    private final TenantSubscriptionJpaRepository subscriptionRepository;

    public PlatformAdminTenantService(TenantJpaRepository tenantRepository,
                                      TenantMembershipJpaRepository membershipRepository,
                                      TenantSubscriptionJpaRepository subscriptionRepository) {
        this.tenantRepository = tenantRepository;
        this.membershipRepository = membershipRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public List<TenantAdminSummaryDto> listAllTenants() {
        return tenantRepository.findAll().stream()
                .map(this::toAdminSummary)
                .toList();
    }

    public TenantAdminSummaryDto getTenantById(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .map(this::toAdminSummary)
                .orElseThrow(() -> new NotFoundException("Tenant not found: " + tenantId));
    }

    @Transactional
    public TenantAdminSummaryDto suspendTenant(UUID tenantId) {
        TenantJpaEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new NotFoundException("Tenant not found: " + tenantId));
        tenant.setStatus(TenantStatus.SUSPENDED);
        tenantRepository.save(tenant);
        return toAdminSummary(tenant);
    }

    public List<TenantBillingAdminDto> listBillingOverview() {
        return tenantRepository.findAll().stream()
                .map(this::toBillingDto)
                .toList();
    }

    private TenantAdminSummaryDto toAdminSummary(TenantJpaEntity t) {
        int memberCount = membershipRepository.findByTenant_Id(t.getId()).size();
        String plan = subscriptionRepository.findByTenantId(t.getId())
                .map(s -> s.getPlanCode() != null ? s.getPlanCode().name() : "NONE")
                .orElse("NONE");
        return new TenantAdminSummaryDto(
                t.getId(), t.getCode(), t.getPublicName(), t.getLegalName(),
                t.getStatus().name(), plan, memberCount,
                t.getTimezone(), t.getLocale(), t.getCurrencyCode(),
                t.getCreatedAt() != null ? t.getCreatedAt().toInstant() : null
        );
    }

    private TenantBillingAdminDto toBillingDto(TenantJpaEntity t) {
        return subscriptionRepository.findByTenantId(t.getId())
                .map(s -> {
                    boolean trialActive = s.getTrialEndsAt() != null
                            && s.getTrialEndsAt().isAfter(java.time.OffsetDateTime.now());
                    return new TenantBillingAdminDto(
                            t.getId(), t.getCode(), t.getPublicName(),
                            s.getStatus() != null ? s.getStatus().name() : "UNKNOWN",
                            s.getPlanCode() != null ? s.getPlanCode().name() : "NONE",
                            t.getCurrencyCode(),
                            s.getCreatedAt() != null ? s.getCreatedAt().toInstant() : null,
                            s.getCurrentPeriodEnd() != null ? s.getCurrentPeriodEnd().toInstant() : null,
                            trialActive
                    );
                })
                .orElse(new TenantBillingAdminDto(
                        t.getId(), t.getCode(), t.getPublicName(),
                        "NO_SUBSCRIPTION", "NONE", t.getCurrencyCode(),
                        null, null, false
                ));
    }
}
