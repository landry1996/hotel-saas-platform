package com.toltect.hotelplatform.distribution.infrastructure.persistence;

import com.toltect.hotelplatform.distribution.domain.model.RateParityAlert;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadRateParityAlertPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveRateParityAlertPort;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.RateParityAlertJpaEntity;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.repository.RateParityAlertJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RateParityAlertJpaAdapter implements SaveRateParityAlertPort, LoadRateParityAlertPort {

    private final RateParityAlertJpaRepository repo;

    public RateParityAlertJpaAdapter(RateParityAlertJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public RateParityAlert save(RateParityAlert a) {
        return toDomain(repo.save(toEntity(a)));
    }

    @Override
    public List<RateParityAlert> loadByChannelId(UUID channelId) {
        return repo.findByChannelId(channelId).stream().map(this::toDomain).toList();
    }

    private RateParityAlert toDomain(RateParityAlertJpaEntity e) {
        return new RateParityAlert(e.getId(), e.getChannelId(), e.getRoomTypeId(), e.getDate(),
                e.getChannelRate(), e.getReferenceRate(), e.getCurrency(),
                e.getDeviationPercent(), e.getAlertedAt(), e.getCreatedAt());
    }

    private RateParityAlertJpaEntity toEntity(RateParityAlert a) {
        RateParityAlertJpaEntity e = new RateParityAlertJpaEntity();
        e.setId(a.id()); e.setChannelId(a.channelId()); e.setRoomTypeId(a.roomTypeId());
        e.setDate(a.date()); e.setChannelRate(a.channelRate()); e.setReferenceRate(a.referenceRate());
        e.setCurrency(a.currency()); e.setDeviationPercent(a.deviationPercent());
        e.setAlertedAt(a.alertedAt()); e.setCreatedAt(a.createdAt());
        return e;
    }
}
