package com.toltect.hotelplatform.booking.infrastructure.persistence;

import com.toltect.hotelplatform.booking.domain.model.Stay;
import com.toltect.hotelplatform.booking.domain.port.out.LoadStayPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveStayPort;
import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.SejourJpaEntity;
import com.toltect.hotelplatform.booking.infrastructure.persistence.repository.ReservationJpaRepository;
import com.toltect.hotelplatform.booking.infrastructure.persistence.repository.SejourJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class StayJpaAdapter implements SaveStayPort, LoadStayPort {
    private final SejourJpaRepository sejourJpaRepository;
    private final ReservationJpaRepository reservationJpaRepository;

    public StayJpaAdapter(SejourJpaRepository sejourJpaRepository, ReservationJpaRepository reservationJpaRepository) {
        this.sejourJpaRepository = sejourJpaRepository;
        this.reservationJpaRepository = reservationJpaRepository;
    }

    @Override
    public Stay save(Stay stay) {
        SejourJpaEntity entity = new SejourJpaEntity();
        entity.setId(stay.id());
        entity.setReservation(reservationJpaRepository.getReferenceById(stay.reservationId()));
        entity.setDateCheckInReelle(stay.dateCheckInReelle());
        entity.setDateCheckOutReelle(stay.dateCheckOutReelle());
        entity.setStatut(stay.statut().name());
        entity.setCreatedAt(stay.createdAt());
        entity.setUpdatedAt(stay.updatedAt());
        return BookingPersistenceMapper.toDomain(sejourJpaRepository.save(entity));
    }

    @Override
    public Optional<Stay> loadByReservationId(UUID reservationId) {
        return sejourJpaRepository.findByReservation_Id(reservationId).map(BookingPersistenceMapper::toDomain);
    }
}
