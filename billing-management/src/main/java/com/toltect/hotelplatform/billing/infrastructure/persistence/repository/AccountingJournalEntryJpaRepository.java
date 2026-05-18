package com.toltect.hotelplatform.billing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.AccountingJournalEntryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AccountingJournalEntryJpaRepository extends JpaRepository<AccountingJournalEntryJpaEntity, UUID> {
}
