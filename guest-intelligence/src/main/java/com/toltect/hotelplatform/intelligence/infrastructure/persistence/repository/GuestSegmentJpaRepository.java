package com.toltect.hotelplatform.intelligence.infrastructure.persistence.repository;

import com.toltect.hotelplatform.intelligence.infrastructure.persistence.entity.GuestSegmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GuestSegmentJpaRepository extends JpaRepository<GuestSegmentJpaEntity, UUID> {
    Optional<GuestSegmentJpaEntity> findByGuestId(UUID guestId);
    List<GuestSegmentJpaEntity> findBySegment(String segment);
}
