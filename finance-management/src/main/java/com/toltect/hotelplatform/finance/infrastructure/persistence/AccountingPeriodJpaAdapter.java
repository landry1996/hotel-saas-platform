package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodPort;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.AccountingPeriodJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AccountingPeriodJpaAdapter implements SaveAccountingPeriodPort, LoadAccountingPeriodPort {
    private final AccountingPeriodJpaRepository repository;
    private final FinancePersistenceMapper mapper;
    public AccountingPeriodJpaAdapter(AccountingPeriodJpaRepository repository, FinancePersistenceMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @Override
    public AccountingPeriod save(AccountingPeriod period) { return mapper.toDomain(repository.save(mapper.toEntity(period))); }
    @Override
    public Optional<AccountingPeriod> loadById(UUID id) { return repository.findById(id).map(mapper::toDomain); }
    @Override
    public List<AccountingPeriod> loadAll() { return repository.findAll().stream().map(mapper::toDomain).toList(); }
}
