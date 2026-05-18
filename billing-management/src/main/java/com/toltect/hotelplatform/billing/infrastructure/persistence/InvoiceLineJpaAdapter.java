package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;
import com.toltect.hotelplatform.billing.domain.port.out.LoadInvoiceLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoiceLinePort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.InvoiceLineJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class InvoiceLineJpaAdapter implements SaveInvoiceLinePort, LoadInvoiceLinePort {
    private final InvoiceLineJpaRepository repository;

    public InvoiceLineJpaAdapter(InvoiceLineJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public InvoiceLine save(InvoiceLine invoiceLine) {
        return BillingPersistenceMapper.toDomain(repository.save(BillingPersistenceMapper.toEntity(invoiceLine)));
    }

    @Override
    public List<InvoiceLine> loadByInvoiceId(UUID invoiceId) {
        return repository.findByInvoiceId(invoiceId).stream().map(BillingPersistenceMapper::toDomain).toList();
    }
}
