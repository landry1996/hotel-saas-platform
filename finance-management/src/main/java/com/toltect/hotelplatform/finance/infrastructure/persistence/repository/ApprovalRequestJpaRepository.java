package com.toltect.hotelplatform.finance.infrastructure.persistence.repository;

import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.ApprovalRequestJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalRequestJpaRepository extends JpaRepository<ApprovalRequestJpaEntity, UUID> {
    List<ApprovalRequestJpaEntity> findByTenantId(UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ApprovalRequestJpaEntity a where a.id = :id")
    Optional<ApprovalRequestJpaEntity> findByIdForUpdate(UUID id);
}
