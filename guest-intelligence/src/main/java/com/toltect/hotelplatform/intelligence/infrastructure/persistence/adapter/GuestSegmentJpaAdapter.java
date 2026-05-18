package com.toltect.hotelplatform.intelligence.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.intelligence.domain.model.GuestSegment;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import com.toltect.hotelplatform.intelligence.domain.port.out.LoadGuestSegmentPort;
import com.toltect.hotelplatform.intelligence.domain.port.out.SaveGuestSegmentPort;
import com.toltect.hotelplatform.intelligence.infrastructure.persistence.entity.GuestSegmentJpaEntity;
import com.toltect.hotelplatform.intelligence.infrastructure.persistence.repository.GuestSegmentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GuestSegmentJpaAdapter implements LoadGuestSegmentPort, SaveGuestSegmentPort {

    private final GuestSegmentJpaRepository repository;

    public GuestSegmentJpaAdapter(GuestSegmentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<GuestSegment> loadByGuestId(UUID guestId) {
        return repository.findByGuestId(guestId).map(this::toDomain);
    }

    @Override
    public List<GuestSegment> loadBySegment(SegmentType segment) {
        return repository.findBySegment(segment.name()).stream().map(this::toDomain).toList();
    }

    @Override
    public List<GuestSegment> loadAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public GuestSegment save(GuestSegment segment) {
        GuestSegmentJpaEntity entity = toEntity(segment);
        return toDomain(repository.save(entity));
    }

    private GuestSegment toDomain(GuestSegmentJpaEntity e) {
        return new GuestSegment(e.getId(), e.getGuestId(),
                SegmentType.valueOf(e.getSegment()),
                e.getRfmScore(), e.getRecencyScore(),
                e.getFrequencyScore(), e.getMonetaryScore(),
                e.getComputedAt(), e.getValidUntil(), e.getTenantCode());
    }

    private GuestSegmentJpaEntity toEntity(GuestSegment s) {
        GuestSegmentJpaEntity e = new GuestSegmentJpaEntity();
        e.setId(s.id());
        e.setGuestId(s.guestId());
        e.setSegment(s.segment().name());
        e.setRfmScore(s.rfmScore());
        e.setRecencyScore(s.recencyScore());
        e.setFrequencyScore(s.frequencyScore());
        e.setMonetaryScore(s.monetaryScore());
        e.setComputedAt(s.computedAt());
        e.setValidUntil(s.validUntil());
        e.setTenantCode(s.tenantCode());
        return e;
    }
}
