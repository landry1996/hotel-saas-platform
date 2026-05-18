package com.toltect.hotelplatform.journey.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.journey.domain.model.UpsellSuggestion;
import com.toltect.hotelplatform.journey.domain.port.out.LoadUpsellSuggestionPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveUpsellSuggestionPort;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.UpsellSuggestionJpaEntity;
import com.toltect.hotelplatform.journey.infrastructure.persistence.repository.UpsellSuggestionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UpsellSuggestionJpaAdapter implements SaveUpsellSuggestionPort, LoadUpsellSuggestionPort {

    private final UpsellSuggestionJpaRepository repository;

    public UpsellSuggestionJpaAdapter(UpsellSuggestionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public UpsellSuggestion save(UpsellSuggestion suggestion) {
        return toDomain(repository.save(toEntity(suggestion)));
    }

    @Override
    public Optional<UpsellSuggestion> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<UpsellSuggestion> loadByGuestId(UUID guestId) {
        return repository.findByGuestId(guestId).stream().map(this::toDomain).toList();
    }

    private UpsellSuggestionJpaEntity toEntity(UpsellSuggestion s) {
        UpsellSuggestionJpaEntity e = new UpsellSuggestionJpaEntity();
        e.setId(s.id());
        e.setGuestId(s.guestId());
        e.setReservationId(s.reservationId());
        e.setType(s.type());
        e.setTitle(s.title());
        e.setDescription(s.description());
        e.setOfferPrice(s.offerPrice());
        e.setCurrency(s.currency());
        e.setStatus(s.status());
        e.setExpiresAt(s.expiresAt());
        e.setRespondedAt(s.respondedAt());
        e.setCreatedAt(s.createdAt());
        return e;
    }

    private UpsellSuggestion toDomain(UpsellSuggestionJpaEntity e) {
        return new UpsellSuggestion(e.getId(), e.getGuestId(), e.getReservationId(), e.getType(),
                e.getTitle(), e.getDescription(), e.getOfferPrice(), e.getCurrency(), e.getStatus(),
                e.getExpiresAt(), e.getRespondedAt(), e.getCreatedAt());
    }
}
