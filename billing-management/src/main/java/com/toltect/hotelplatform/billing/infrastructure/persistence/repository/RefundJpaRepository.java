package com.toltect.hotelplatform.billing.infrastructure.persistence.repository;

import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.RefundJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundJpaRepository extends JpaRepository<RefundJpaEntity, UUID> {
    List<RefundJpaEntity> findByPaymentId(UUID paymentId);
}
