package com.toltect.hotelplatform.booking.infrastructure.persistence;

import com.toltect.hotelplatform.booking.domain.model.Reservation;
import com.toltect.hotelplatform.booking.domain.port.out.LoadReservationPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveReservationPort;
import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.ReservationJpaEntity;
import com.toltect.hotelplatform.booking.infrastructure.persistence.repository.ReservationJpaRepository;
import com.toltect.hotelplatform.guest.infrastructure.persistence.repository.ClientJpaRepository;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.repository.ChambreJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ReservationJpaAdapter implements LoadReservationPort, SaveReservationPort {
    private final ReservationJpaRepository reservationJpaRepository;
    private final ClientJpaRepository clientJpaRepository;
    private final ChambreJpaRepository chambreJpaRepository;

    public ReservationJpaAdapter(ReservationJpaRepository reservationJpaRepository,
                                 ClientJpaRepository clientJpaRepository,
                                 ChambreJpaRepository chambreJpaRepository) {
        this.reservationJpaRepository = reservationJpaRepository;
        this.clientJpaRepository = clientJpaRepository;
        this.chambreJpaRepository = chambreJpaRepository;
    }

    @Override
    public Optional<Reservation> loadById(UUID reservationId) {
        return reservationJpaRepository.findById(reservationId).map(BookingPersistenceMapper::toDomain);
    }

    @Override
    public List<Reservation> loadAll() {
        return reservationJpaRepository.findAll().stream().map(BookingPersistenceMapper::toDomain).toList();
    }

    @Override
    public List<Reservation> loadByGuestId(UUID guestId) {
        return reservationJpaRepository.findByClient_Id(guestId).stream()
                .map(BookingPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Reservation save(Reservation reservation) {
        ReservationJpaEntity entity = new ReservationJpaEntity();
        entity.setId(reservation.id());
        entity.setClient(clientJpaRepository.getReferenceById(reservation.guestId()));
        entity.setChambre(chambreJpaRepository.getReferenceById(reservation.roomId()));
        entity.setCodeReservation(reservation.codeReservation());
        entity.setDateReservation(reservation.dateReservation());
        entity.setDateArriveePrevue(reservation.dateArriveePrevue());
        entity.setDateDepartPrevue(reservation.dateDepartPrevue());
        entity.setNombreAdultes(reservation.nombreAdultes());
        entity.setNombreEnfants(reservation.nombreEnfants());
        entity.setStatut(reservation.statut().name());
        entity.setMontantTotal(reservation.montantTotal());
        entity.setDevise(reservation.devise());
        entity.setCreatedAt(reservation.createdAt());
        entity.setUpdatedAt(reservation.updatedAt());
        return BookingPersistenceMapper.toDomain(reservationJpaRepository.save(entity));
    }
}
