package com.toltect.hotelplatform.revenue.infrastructure.persistence.repository;

import com.toltect.hotelplatform.revenue.infrastructure.persistence.entity.DemandForecastJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DemandForecastJpaRepository extends JpaRepository<DemandForecastJpaEntity, UUID> {
    List<DemandForecastJpaEntity> findByRoomTypeIdAndForecastDateBetween(
            UUID roomTypeId, LocalDate from, LocalDate to);
}
