package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.domain.model.MeterKey;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.UsageMeterJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsageMeterJpaRepository extends JpaRepository<UsageMeterJpaEntity, UUID> {

    Optional<UsageMeterJpaEntity> findByTenantIdAndMeterKeyAndPeriodStart(
            UUID tenantId, MeterKey meterKey, OffsetDateTime periodStart);

    List<UsageMeterJpaEntity> findByTenantIdAndMeterKey(UUID tenantId, MeterKey meterKey);

    @Modifying
    @Query("UPDATE UsageMeterJpaEntity u SET u.quantity = u.quantity + :delta " +
           "WHERE u.tenantId = :tenantId AND u.meterKey = :meterKey AND u.periodStart = :periodStart")
    int incrementQuantity(@Param("tenantId") UUID tenantId,
                          @Param("meterKey") MeterKey meterKey,
                          @Param("periodStart") OffsetDateTime periodStart,
                          @Param("delta") long delta);
}
