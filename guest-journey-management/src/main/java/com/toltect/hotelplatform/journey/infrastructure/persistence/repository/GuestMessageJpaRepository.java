package com.toltect.hotelplatform.journey.infrastructure.persistence.repository;

import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.GuestMessageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GuestMessageJpaRepository extends JpaRepository<GuestMessageJpaEntity, UUID> {
    List<GuestMessageJpaEntity> findByStayIdOrderBySentAtAsc(UUID stayId);
}
