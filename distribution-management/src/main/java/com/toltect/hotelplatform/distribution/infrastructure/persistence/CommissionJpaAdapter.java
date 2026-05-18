package com.toltect.hotelplatform.distribution.infrastructure.persistence;

import com.toltect.hotelplatform.distribution.domain.model.CommissionEntry;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadCommissionEntryPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveCommissionEntryPort;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.CommissionEntryJpaEntity;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.repository.CommissionEntryJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class CommissionJpaAdapter implements SaveCommissionEntryPort, LoadCommissionEntryPort {

    private final CommissionEntryJpaRepository repo;

    public CommissionJpaAdapter(CommissionEntryJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public CommissionEntry save(CommissionEntry c) {
        return toDomain(repo.save(toEntity(c)));
    }

    @Override
    public List<CommissionEntry> loadByChannelId(UUID channelId) {
        return repo.findByChannelId(channelId).stream().map(this::toDomain).toList();
    }

    private CommissionEntry toDomain(CommissionEntryJpaEntity e) {
        return new CommissionEntry(e.getId(), e.getChannelId(), e.getExternalRef(),
                e.getBaseAmount(), e.getCommissionRate(), e.getCommissionAmount(),
                e.getCurrency(), e.getBillingPeriod(), e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private CommissionEntryJpaEntity toEntity(CommissionEntry c) {
        CommissionEntryJpaEntity e = new CommissionEntryJpaEntity();
        e.setId(c.id()); e.setChannelId(c.channelId()); e.setExternalRef(c.externalRef());
        e.setBaseAmount(c.baseAmount()); e.setCommissionRate(c.commissionRate());
        e.setCommissionAmount(c.commissionAmount()); e.setCurrency(c.currency());
        e.setBillingPeriod(c.billingPeriod()); e.setStatus(c.status());
        e.setCreatedAt(c.createdAt()); e.setUpdatedAt(c.updatedAt());
        return e;
    }
}
