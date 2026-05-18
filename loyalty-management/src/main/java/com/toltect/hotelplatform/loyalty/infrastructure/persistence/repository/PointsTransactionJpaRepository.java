package com.toltect.hotelplatform.loyalty.infrastructure.persistence.repository;

import com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity.PointsTransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PointsTransactionJpaRepository extends JpaRepository<PointsTransactionJpaEntity, UUID> {
    List<PointsTransactionJpaEntity> findByAccountId(UUID accountId);
}
