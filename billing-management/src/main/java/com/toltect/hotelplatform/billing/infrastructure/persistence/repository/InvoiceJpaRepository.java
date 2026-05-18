package com.toltect.hotelplatform.billing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.InvoiceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceJpaRepository extends JpaRepository<InvoiceJpaEntity, UUID> {
    Optional<InvoiceJpaEntity> findByStayId(UUID stayId);
}
