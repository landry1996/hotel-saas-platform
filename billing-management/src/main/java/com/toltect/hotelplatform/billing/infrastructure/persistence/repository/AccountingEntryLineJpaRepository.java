package com.toltect.hotelplatform.billing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.AccountingEntryLineJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AccountingEntryLineJpaRepository extends JpaRepository<AccountingEntryLineJpaEntity, UUID> {
    List<AccountingEntryLineJpaEntity> findByJournalEntryId(UUID journalEntryId);
}
