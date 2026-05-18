package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.FeatureFlagDto;
import com.toltect.hotelplatform.platform.core.domain.model.FeatureFlagOverride;
import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;
import com.toltect.hotelplatform.platform.core.domain.model.TenantSubscription;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.FeatureFlagJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.FeatureFlagJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class FeatureAccessService {

    private final SubscriptionApplicationService subscriptionService;
    private final FeatureFlagJpaRepository featureFlagRepository;
    private final TenantJpaRepository tenantRepository;

    public FeatureAccessService(SubscriptionApplicationService subscriptionService,
                                FeatureFlagJpaRepository featureFlagRepository,
                                TenantJpaRepository tenantRepository) {
        this.subscriptionService = subscriptionService;
        this.featureFlagRepository = featureFlagRepository;
        this.tenantRepository = tenantRepository;
    }

    public boolean isEnabled(UUID tenantId, PlanFeature feature) {
        // 1. Per-tenant override wins over plan
        Optional<FeatureFlagJpaEntity> override = featureFlagRepository
                .findByTenantIdAndFeatureKey(tenantId, feature);
        if (override.isPresent()) {
            return override.get().isEnabled();
        }
        // 2. Fall back to plan
        return subscriptionService.loadDomainByTenantId(tenantId)
                .filter(TenantSubscription::isActive)
                .map(s -> s.plan().includes(feature))
                .orElse(false);
    }

    public boolean isEnabledByCode(String tenantCode, PlanFeature feature) {
        return tenantRepository.findByCode(tenantCode)
                .map(t -> isEnabled(t.getId(), feature))
                .orElse(false);
    }

    @Transactional
    public FeatureFlagDto setOverride(UUID tenantId, PlanFeature feature, boolean enabled, String reason) {
        FeatureFlagJpaEntity entity = featureFlagRepository
                .findByTenantIdAndFeatureKey(tenantId, feature)
                .orElseGet(() -> {
                    FeatureFlagJpaEntity e = new FeatureFlagJpaEntity();
                    e.setId(UUID.randomUUID());
                    e.setTenantId(tenantId);
                    e.setFeatureKey(feature);
                    return e;
                });
        entity.setEnabled(enabled);
        entity.setOverrideReason(reason);
        return FeatureFlagDto.from(toDomain(featureFlagRepository.save(entity)));
    }

    @Transactional
    public void removeOverride(UUID tenantId, PlanFeature feature) {
        featureFlagRepository.findByTenantIdAndFeatureKey(tenantId, feature)
                .ifPresent(featureFlagRepository::delete);
    }

    public List<FeatureFlagDto> listOverrides(UUID tenantId) {
        return featureFlagRepository.findByTenantId(tenantId).stream()
                .map(e -> FeatureFlagDto.from(toDomain(e)))
                .toList();
    }

    private FeatureFlagOverride toDomain(FeatureFlagJpaEntity e) {
        return new FeatureFlagOverride(
                e.getId(), e.getTenantId(), e.getFeatureKey(),
                e.isEnabled(), e.getOverrideReason(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
