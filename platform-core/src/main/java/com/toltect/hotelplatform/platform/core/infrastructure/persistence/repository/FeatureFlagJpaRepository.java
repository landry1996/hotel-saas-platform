package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.FeatureFlagJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeatureFlagJpaRepository extends JpaRepository<FeatureFlagJpaEntity, UUID> {
    List<FeatureFlagJpaEntity> findByTenantId(UUID tenantId);
    Optional<FeatureFlagJpaEntity> findByTenantIdAndFeatureKey(UUID tenantId, PlanFeature featureKey);
}
