package com.toltect.hotelplatform.journey.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOut;
import com.toltect.hotelplatform.journey.domain.port.out.LoadDigitalCheckOutPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveDigitalCheckOutPort;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.DigitalCheckOutJpaEntity;
import com.toltect.hotelplatform.journey.infrastructure.persistence.repository.DigitalCheckOutJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class DigitalCheckOutJpaAdapter implements SaveDigitalCheckOutPort, LoadDigitalCheckOutPort {

    private final DigitalCheckOutJpaRepository repository;

    public DigitalCheckOutJpaAdapter(DigitalCheckOutJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public DigitalCheckOut save(DigitalCheckOut checkOut) {
        return toDomain(repository.save(toEntity(checkOut)));
    }

    @Override
    public Optional<DigitalCheckOut> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<DigitalCheckOut> loadByReservationId(UUID reservationId) {
        return repository.findByReservationId(reservationId).map(this::toDomain);
    }

    private DigitalCheckOutJpaEntity toEntity(DigitalCheckOut c) {
        DigitalCheckOutJpaEntity e = new DigitalCheckOutJpaEntity();
        e.setId(c.id());
        e.setReservationId(c.reservationId());
        e.setGuestId(c.guestId());
        e.setStatus(c.status());
        e.setRequestedCheckoutTime(c.requestedCheckoutTime());
        e.setFeedbackNote(c.feedbackNote());
        e.setRequestedAt(c.requestedAt());
        e.setConfirmedAt(c.confirmedAt());
        e.setCreatedAt(c.createdAt());
        return e;
    }

    private DigitalCheckOut toDomain(DigitalCheckOutJpaEntity e) {
        return new DigitalCheckOut(e.getId(), e.getReservationId(), e.getGuestId(), e.getStatus(),
                e.getRequestedCheckoutTime(), e.getFeedbackNote(), e.getRequestedAt(), e.getConfirmedAt(), e.getCreatedAt());
    }
}
