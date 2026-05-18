package com.toltect.hotelplatform.finance.infrastructure.persistence.repository;

import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.AccountingPeriodJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AccountingPeriodJpaRepository extends JpaRepository<AccountingPeriodJpaEntity, UUID> {
}
