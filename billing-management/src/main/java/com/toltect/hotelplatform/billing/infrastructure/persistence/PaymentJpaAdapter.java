package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.port.out.LoadPaymentPort;
import com.toltect.hotelplatform.billing.domain.port.out.SavePaymentPort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.PaymentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentJpaAdapter implements SavePaymentPort, LoadPaymentPort {
    private final PaymentJpaRepository repository;

    public PaymentJpaAdapter(PaymentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment save(Payment payment) {
        return BillingPersistenceMapper.toDomain(repository.save(BillingPersistenceMapper.toEntity(payment)));
    }

    @Override
    public List<Payment> loadByReservationId(UUID reservationId) {
        return repository.findByReservationId(reservationId).stream().map(BillingPersistenceMapper::toDomain).toList();
    }

    @Override
    public Optional<Payment> loadById(UUID paymentId) {
        return repository.findById(paymentId).map(BillingPersistenceMapper::toDomain);
    }
}
