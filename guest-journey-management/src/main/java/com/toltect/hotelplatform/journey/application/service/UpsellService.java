package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.journey.application.command.CreateUpsellSuggestionCommand;
import com.toltect.hotelplatform.journey.application.dto.UpsellSuggestionDto;
import com.toltect.hotelplatform.journey.domain.event.UpsellAcceptedEvent;
import com.toltect.hotelplatform.journey.domain.model.UpsellStatus;
import com.toltect.hotelplatform.journey.domain.model.UpsellSuggestion;
import com.toltect.hotelplatform.journey.domain.port.in.UpsellUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.LoadUpsellSuggestionPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveUpsellSuggestionPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class UpsellService implements UpsellUseCase {

    private final SaveUpsellSuggestionPort savePort;
    private final LoadUpsellSuggestionPort loadPort;
    private final ApplicationEventPublisher eventPublisher;

    public UpsellService(SaveUpsellSuggestionPort savePort,
                         LoadUpsellSuggestionPort loadPort,
                         ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UpsellSuggestionDto suggestUpsell(CreateUpsellSuggestionCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        UpsellSuggestion suggestion = new UpsellSuggestion(
                UUID.randomUUID(),
                command.guestId(),
                command.reservationId(),
                command.type(),
                command.title(),
                command.description(),
                command.offerPrice(),
                command.currency(),
                UpsellStatus.SENT,
                command.expiresAt(),
                null,
                now
        );
        return toDto(savePort.save(suggestion));
    }

    @Override
    public UpsellSuggestionDto acceptSuggestion(UUID suggestionId) {
        UpsellSuggestion s = load(suggestionId);
        OffsetDateTime now = OffsetDateTime.now();
        UpsellSuggestion accepted = withStatus(s, UpsellStatus.ACCEPTED, now);
        UpsellSuggestion saved = savePort.save(accepted);
        eventPublisher.publishEvent(new UpsellAcceptedEvent(
                saved.id(), saved.guestId(), saved.reservationId(), saved.type(), Instant.now()));
        return toDto(saved);
    }

    @Override
    public UpsellSuggestionDto declineSuggestion(UUID suggestionId) {
        UpsellSuggestion s = load(suggestionId);
        return toDto(savePort.save(withStatus(s, UpsellStatus.DECLINED, OffsetDateTime.now())));
    }

    private UpsellSuggestion load(UUID id) {
        return loadPort.loadById(id)
                .orElseThrow(() -> new IllegalArgumentException("Suggestion not found: " + id));
    }

    private UpsellSuggestion withStatus(UpsellSuggestion s, UpsellStatus status, OffsetDateTime respondedAt) {
        return new UpsellSuggestion(s.id(), s.guestId(), s.reservationId(), s.type(), s.title(),
                s.description(), s.offerPrice(), s.currency(), status, s.expiresAt(), respondedAt, s.createdAt());
    }

    private UpsellSuggestionDto toDto(UpsellSuggestion s) {
        return new UpsellSuggestionDto(s.id(), s.guestId(), s.reservationId(), s.type(), s.title(),
                s.description(), s.offerPrice(), s.currency(), s.status(), s.expiresAt(), s.respondedAt(), s.createdAt());
    }
}
