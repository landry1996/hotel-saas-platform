package com.toltect.hotelplatform.loyalty.infrastructure.persistence.repository;

import com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity.LoyaltyAccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountJpaRepository extends JpaRepository<LoyaltyAccountJpaEntity, UUID> {
    Optional<LoyaltyAccountJpaEntity> findByGuestId(UUID guestId);
}
