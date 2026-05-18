package com.toltect.hotelplatform.intelligence.infrastructure.persistence.repository;

import com.toltect.hotelplatform.intelligence.infrastructure.persistence.entity.GuestRecommendationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GuestRecommendationJpaRepository extends JpaRepository<GuestRecommendationJpaEntity, UUID> {
    List<GuestRecommendationJpaEntity> findByGuestIdAndStatus(UUID guestId, String status);
}
