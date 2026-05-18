package com.toltect.hotelplatform.pricing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.pricing.infrastructure.persistence.entity.PricingRuleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PricingRuleJpaRepository extends JpaRepository<PricingRuleJpaEntity, UUID> {
    List<PricingRuleJpaEntity> findByRoomTypeId(UUID roomTypeId);

    @Query("SELECT r FROM PricingRuleJpaEntity r WHERE r.roomTypeId = :roomTypeId AND r.active = true AND r.validFrom <= :date AND r.validTo >= :date")
    List<PricingRuleJpaEntity> findActiveByRoomTypeAndDate(@Param("roomTypeId") UUID roomTypeId, @Param("date") LocalDate date);
}
