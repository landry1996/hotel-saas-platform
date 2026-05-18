package com.toltect.hotelplatform.revenue.infrastructure.persistence.repository;

import com.toltect.hotelplatform.revenue.infrastructure.persistence.entity.RevenueRecommendationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RevenueRecommendationJpaRepository extends JpaRepository<RevenueRecommendationJpaEntity, UUID> {
    List<RevenueRecommendationJpaEntity> findByRoomTypeIdAndTargetDateBetween(
            UUID roomTypeId, LocalDate from, LocalDate to);
}
