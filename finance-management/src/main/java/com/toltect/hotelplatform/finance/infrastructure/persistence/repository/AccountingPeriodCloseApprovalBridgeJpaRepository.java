package com.toltect.hotelplatform.finance.infrastructure.persistence.repository;

import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.AccountingPeriodCloseApprovalBridgeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountingPeriodCloseApprovalBridgeJpaRepository extends JpaRepository<AccountingPeriodCloseApprovalBridgeJpaEntity, UUID> {
    Optional<AccountingPeriodCloseApprovalBridgeJpaEntity> findByCloseJobId(UUID closeJobId);
}
