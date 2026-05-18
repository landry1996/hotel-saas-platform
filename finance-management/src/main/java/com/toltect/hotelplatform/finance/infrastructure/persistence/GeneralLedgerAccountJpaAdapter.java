package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.GeneralLedgerAccount;
import com.toltect.hotelplatform.finance.domain.port.out.LoadLedgerAccountPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveLedgerAccountPort;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.GeneralLedgerAccountJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeneralLedgerAccountJpaAdapter implements SaveLedgerAccountPort, LoadLedgerAccountPort {
    private final GeneralLedgerAccountJpaRepository repository;
    private final FinancePersistenceMapper mapper;
    public GeneralLedgerAccountJpaAdapter(GeneralLedgerAccountJpaRepository repository, FinancePersistenceMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @Override
    public GeneralLedgerAccount save(GeneralLedgerAccount account) { return mapper.toDomain(repository.save(mapper.toEntity(account))); }
    @Override
    public List<GeneralLedgerAccount> loadAll() { return repository.findAll().stream().map(mapper::toDomain).toList(); }
}
