package com.toltect.hotelplatform.billing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.InvoiceLineJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvoiceLineJpaRepository extends JpaRepository<InvoiceLineJpaEntity, UUID> {
    List<InvoiceLineJpaEntity> findByInvoiceId(UUID invoiceId);
}
