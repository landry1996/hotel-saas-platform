package com.toltect.hotelplatform.journey.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckIn;
import com.toltect.hotelplatform.journey.domain.port.out.LoadDigitalCheckInPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveDigitalCheckInPort;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.DigitalCheckInJpaEntity;
import com.toltect.hotelplatform.journey.infrastructure.persistence.repository.DigitalCheckInJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class DigitalCheckInJpaAdapter implements SaveDigitalCheckInPort, LoadDigitalCheckInPort {

    private final DigitalCheckInJpaRepository repository;

    public DigitalCheckInJpaAdapter(DigitalCheckInJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public DigitalCheckIn save(DigitalCheckIn checkIn) {
        return toDomain(repository.save(toEntity(checkIn)));
    }

    @Override
    public Optional<DigitalCheckIn> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<DigitalCheckIn> loadByReservationId(UUID reservationId) {
        return repository.findByReservationId(reservationId).map(this::toDomain);
    }

    private DigitalCheckInJpaEntity toEntity(DigitalCheckIn c) {
        DigitalCheckInJpaEntity e = new DigitalCheckInJpaEntity();
        e.setId(c.id());
        e.setReservationId(c.reservationId());
        e.setGuestId(c.guestId());
        e.setStatus(c.status());
        e.setEstimatedArrivalTime(c.estimatedArrivalTime());
        e.setDocumentVerified(c.documentVerified());
        e.setPreferenceNotes(c.preferenceNotes());
        e.setSubmittedAt(c.submittedAt());
        e.setConfirmedAt(c.confirmedAt());
        e.setCreatedAt(c.createdAt());
        return e;
    }

    private DigitalCheckIn toDomain(DigitalCheckInJpaEntity e) {
        return new DigitalCheckIn(e.getId(), e.getReservationId(), e.getGuestId(), e.getStatus(),
                e.getEstimatedArrivalTime(), e.isDocumentVerified(), e.getPreferenceNotes(),
                e.getSubmittedAt(), e.getConfirmedAt(), e.getCreatedAt());
    }
}
