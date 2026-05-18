package com.toltect.hotelplatform.finance.infrastructure.persistence.repository;

import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.GeneralLedgerAccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GeneralLedgerAccountJpaRepository extends JpaRepository<GeneralLedgerAccountJpaEntity, UUID> {
}
