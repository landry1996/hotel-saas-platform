package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.port.out.LoadInvoicePort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoicePort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.InvoiceJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InvoiceJpaAdapter implements SaveInvoicePort, LoadInvoicePort {
    private final InvoiceJpaRepository repository;

    public InvoiceJpaAdapter(InvoiceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Invoice save(Invoice invoice) {
        return BillingPersistenceMapper.toDomain(repository.save(BillingPersistenceMapper.toEntity(invoice)));
    }

    @Override
    public Optional<Invoice> loadById(UUID invoiceId) {
        return repository.findById(invoiceId).map(BillingPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Invoice> loadByStayId(UUID stayId) {
        return repository.findByStayId(stayId).map(BillingPersistenceMapper::toDomain);
    }

    @Override
    public List<Invoice> loadAll() {
        return repository.findAll().stream().map(BillingPersistenceMapper::toDomain).toList();
    }
}
