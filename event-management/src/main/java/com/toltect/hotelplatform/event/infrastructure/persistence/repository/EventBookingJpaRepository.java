package com.toltect.hotelplatform.event.infrastructure.persistence.repository;

import com.toltect.hotelplatform.event.infrastructure.persistence.entity.EventBookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventBookingJpaRepository extends JpaRepository<EventBookingJpaEntity, UUID> {
    List<EventBookingJpaEntity> findByEventId(UUID eventId);
}
