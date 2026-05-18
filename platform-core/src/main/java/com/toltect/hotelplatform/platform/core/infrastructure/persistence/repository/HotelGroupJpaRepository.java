package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.HotelGroupJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface HotelGroupJpaRepository extends JpaRepository<HotelGroupJpaEntity, UUID> {
    Optional<HotelGroupJpaEntity> findByCode(String code);
    boolean existsByCode(String code);
}
