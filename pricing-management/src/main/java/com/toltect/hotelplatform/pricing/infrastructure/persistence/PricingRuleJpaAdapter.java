package com.toltect.hotelplatform.pricing.infrastructure.persistence;

import com.toltect.hotelplatform.pricing.domain.model.PricingRule;
import com.toltect.hotelplatform.pricing.domain.port.out.LoadPricingRulePort;
import com.toltect.hotelplatform.pricing.domain.port.out.SavePricingRulePort;
import com.toltect.hotelplatform.pricing.infrastructure.persistence.entity.PricingRuleJpaEntity;
import com.toltect.hotelplatform.pricing.infrastructure.persistence.repository.PricingRuleJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PricingRuleJpaAdapter implements SavePricingRulePort, LoadPricingRulePort {
    private final PricingRuleJpaRepository repository;

    public PricingRuleJpaAdapter(PricingRuleJpaRepository repository) {
        this.repository = repository;
    }

    @Override public PricingRule save(PricingRule r) { return toDomain(repository.save(toEntity(r))); }
    @Override public Optional<PricingRule> loadById(UUID id) { return repository.findById(id).map(this::toDomain); }
    @Override public List<PricingRule> loadAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public List<PricingRule> loadByRoomTypeId(UUID roomTypeId) { return repository.findByRoomTypeId(roomTypeId).stream().map(this::toDomain).toList(); }
    @Override public List<PricingRule> loadActiveByRoomTypeAndDate(UUID roomTypeId, LocalDate date) { return repository.findActiveByRoomTypeAndDate(roomTypeId, date).stream().map(this::toDomain).toList(); }

    private PricingRule toDomain(PricingRuleJpaEntity e) {
        return new PricingRule(e.getId(), e.getRoomTypeId(), e.getName(), e.getType(), e.getBaseRate(),
                e.getModifier(), e.getValidFrom(), e.getValidTo(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private PricingRuleJpaEntity toEntity(PricingRule r) {
        PricingRuleJpaEntity e = new PricingRuleJpaEntity();
        e.setId(r.id()); e.setRoomTypeId(r.roomTypeId()); e.setName(r.name()); e.setType(r.type());
        e.setBaseRate(r.baseRate()); e.setModifier(r.modifier()); e.setValidFrom(r.validFrom());
        e.setValidTo(r.validTo()); e.setActive(r.active()); e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
