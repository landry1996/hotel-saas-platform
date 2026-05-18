package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.AccountingEntryLine;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingEntryLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveAccountingEntryLinePort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.AccountingEntryLineJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AccountingEntryLineJpaAdapter implements SaveAccountingEntryLinePort, LoadAccountingEntryLinePort {
    private final AccountingEntryLineJpaRepository repository;

    public AccountingEntryLineJpaAdapter(AccountingEntryLineJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveLines(List<AccountingEntryLine> lines) {
        repository.saveAll(lines.stream().map(AccountingPersistenceMapper::toEntity).toList());
    }

    @Override
    public List<AccountingEntryLine> loadByJournalEntryId(UUID journalEntryId) {
        return repository.findByJournalEntryId(journalEntryId).stream()
                .map(AccountingPersistenceMapper::toDomain)
                .toList();
    }
}
