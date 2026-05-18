package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseStatus;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodCloseJobPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodCloseJobPort;
import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.AccountingPeriodCloseJobJpaEntity;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.AccountingPeriodCloseJobJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccountingPeriodCloseJobJpaAdapter implements SaveAccountingPeriodCloseJobPort, LoadAccountingPeriodCloseJobPort {
    private final AccountingPeriodCloseJobJpaRepository repository;
    public AccountingPeriodCloseJobJpaAdapter(AccountingPeriodCloseJobJpaRepository repository) { this.repository = repository; }
    @Override public Optional<AccountingPeriodCloseJob> loadById(java.util.UUID id) { return repository.findById(id).map(this::toDomain); }
    @Override public Optional<AccountingPeriodCloseJob> loadByIdForUpdate(java.util.UUID id) { return repository.findByIdForUpdate(id).map(this::toDomain); }
    @Override public AccountingPeriodCloseJob save(AccountingPeriodCloseJob job) { return toDomain(repository.save(toEntity(job))); }
    private AccountingPeriodCloseJob toDomain(AccountingPeriodCloseJobJpaEntity e) { return new AccountingPeriodCloseJob(e.getId(), e.getPeriodId(), AccountingPeriodCloseStatus.valueOf(e.getStatus()), e.getStartedAt(), e.getCompletedAt(), e.getRequestedBy(), e.getFailureReason(), e.getVersion()); }
    private AccountingPeriodCloseJobJpaEntity toEntity(AccountingPeriodCloseJob d) { AccountingPeriodCloseJobJpaEntity e = new AccountingPeriodCloseJobJpaEntity(); e.setId(d.id()); e.setPeriodId(d.periodId()); e.setStatus(d.status().name()); e.setStartedAt(d.startedAt()); e.setCompletedAt(d.completedAt()); e.setRequestedBy(d.requestedBy()); e.setFailureReason(d.failureReason()); e.setVersion(d.version()); return e; }
}
