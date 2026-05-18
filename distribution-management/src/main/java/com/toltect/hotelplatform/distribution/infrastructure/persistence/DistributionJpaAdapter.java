package com.toltect.hotelplatform.distribution.infrastructure.persistence;

import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;
import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;
import com.toltect.hotelplatform.distribution.domain.port.out.*;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.ChannelRatePlanJpaEntity;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.DistributionChannelJpaEntity;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.repository.ChannelRatePlanJpaRepository;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.repository.DistributionChannelJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DistributionJpaAdapter implements SaveDistributionChannelPort, LoadDistributionChannelPort,
        SaveChannelRatePlanPort, LoadChannelRatePlanPort {

    private final DistributionChannelJpaRepository channelRepo;
    private final ChannelRatePlanJpaRepository ratePlanRepo;

    public DistributionJpaAdapter(DistributionChannelJpaRepository channelRepo,
                                   ChannelRatePlanJpaRepository ratePlanRepo) {
        this.channelRepo = channelRepo;
        this.ratePlanRepo = ratePlanRepo;
    }

    @Override public DistributionChannel save(DistributionChannel c) { return toDomain(channelRepo.save(toEntity(c))); }
    @Override public Optional<DistributionChannel> loadById(UUID id) { return channelRepo.findById(id).map(this::toDomain); }
    @Override public List<DistributionChannel> loadAll() { return channelRepo.findAll().stream().map(this::toDomain).toList(); }

    @Override public ChannelRatePlan save(ChannelRatePlan r) { return toDomain(ratePlanRepo.save(toEntity(r))); }
    @Override public List<ChannelRatePlan> loadByChannelId(UUID channelId) { return ratePlanRepo.findByChannelId(channelId).stream().map(this::toDomain).toList(); }

    private DistributionChannel toDomain(DistributionChannelJpaEntity e) {
        return new DistributionChannel(e.getId(), e.getName(), e.getType(), e.getExternalCode(),
                e.isActive(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private DistributionChannelJpaEntity toEntity(DistributionChannel c) {
        DistributionChannelJpaEntity e = new DistributionChannelJpaEntity();
        e.setId(c.id()); e.setName(c.name()); e.setType(c.type()); e.setExternalCode(c.externalCode());
        e.setActive(c.active()); e.setCreatedAt(c.createdAt()); e.setUpdatedAt(c.updatedAt());
        return e;
    }
    private ChannelRatePlan toDomain(ChannelRatePlanJpaEntity e) {
        return new ChannelRatePlan(e.getId(), e.getChannelId(), e.getName(), e.getRoomTypeId(),
                e.getRate(), e.getCurrency(), e.getCommissionRate(), e.isActive(),
                e.getValidFrom(), e.getValidTo(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private ChannelRatePlanJpaEntity toEntity(ChannelRatePlan r) {
        ChannelRatePlanJpaEntity e = new ChannelRatePlanJpaEntity();
        e.setId(r.id()); e.setChannelId(r.channelId()); e.setName(r.name()); e.setRoomTypeId(r.roomTypeId());
        e.setRate(r.rate()); e.setCurrency(r.currency()); e.setCommissionRate(r.commissionRate());
        e.setActive(r.active()); e.setValidFrom(r.validFrom()); e.setValidTo(r.validTo());
        e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
