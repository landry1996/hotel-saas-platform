package com.toltect.hotelplatform.workflow.infrastructure.persistence.repository;

import com.toltect.hotelplatform.workflow.infrastructure.persistence.entity.SagaInstanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SagaInstanceJpaRepository extends JpaRepository<SagaInstanceJpaEntity, UUID> {
    List<SagaInstanceJpaEntity> findByCorrelationId(UUID correlationId);
    List<SagaInstanceJpaEntity> findByType(String type);
    List<SagaInstanceJpaEntity> findByState(String state);
}
