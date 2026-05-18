package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingJournalEntryPort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveAccountingJournalPort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.AccountingJournalEntryJpaRepository;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class AccountingJournalJpaAdapter implements SaveAccountingJournalPort, LoadAccountingJournalEntryPort {
    private final AccountingJournalEntryJpaRepository repository;

    public AccountingJournalJpaAdapter(AccountingJournalEntryJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public AccountingJournalEntry saveJournal(AccountingJournalEntry entry) {
        return AccountingPersistenceMapper.toDomain(repository.save(AccountingPersistenceMapper.toEntity(entry)));
    }

    @Override
    public List<AccountingJournalEntry> loadAll() {
        return repository.findAll().stream().map(AccountingPersistenceMapper::toDomain).toList();
    }

    @Override
    public List<AccountingJournalEntry> loadBetween(OffsetDateTime fromInclusive, OffsetDateTime toExclusive) {
        return repository.findAll().stream()
                .filter(e -> !e.getCreatedAt().isBefore(fromInclusive) && e.getCreatedAt().isBefore(toExclusive))
                .map(AccountingPersistenceMapper::toDomain)
                .toList();
    }
}

