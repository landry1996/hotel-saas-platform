package com.toltect.hotelplatform.journey.infrastructure.persistence.repository;

import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.UpsellSuggestionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UpsellSuggestionJpaRepository extends JpaRepository<UpsellSuggestionJpaEntity, UUID> {
    List<UpsellSuggestionJpaEntity> findByGuestId(UUID guestId);
}
