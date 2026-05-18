package com.toltect.hotelplatform.concierge.infrastructure.persistence.repository;

import com.toltect.hotelplatform.concierge.infrastructure.persistence.entity.ConciergeRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConciergeRequestJpaRepository extends JpaRepository<ConciergeRequestJpaEntity, UUID> {}
