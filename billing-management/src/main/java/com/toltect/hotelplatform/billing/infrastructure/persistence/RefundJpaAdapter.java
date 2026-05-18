package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.Refund;
import com.toltect.hotelplatform.billing.domain.port.out.LoadRefundPort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveRefundPort;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.RefundJpaEntity;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.RefundJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RefundJpaAdapter implements SaveRefundPort, LoadRefundPort {
    private final RefundJpaRepository repository;

    public RefundJpaAdapter(RefundJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Refund save(Refund refund) {
        return BillingPersistenceMapper.toDomain(repository.save(BillingPersistenceMapper.toEntity(refund)));
    }

    @Override
    public List<Refund> loadByPaymentId(UUID paymentId) {
        return repository.findByPaymentId(paymentId).stream().map(BillingPersistenceMapper::toDomain).toList();
    }
}
