package com.toltect.hotelplatform.finance.infrastructure.persistence.repository;

import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.AccountingPeriodCloseJobJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface AccountingPeriodCloseJobJpaRepository extends JpaRepository<AccountingPeriodCloseJobJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from AccountingPeriodCloseJobJpaEntity c where c.id = :id")
    Optional<AccountingPeriodCloseJobJpaEntity> findByIdForUpdate(UUID id);
}
