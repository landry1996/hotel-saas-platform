package com.toltect.hotelplatform.booking.application.service;

import com.toltect.hotelplatform.booking.application.command.CreateReservationCommand;
import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.application.dto.StayDto;
import com.toltect.hotelplatform.booking.application.mapper.BookingMapper;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import com.toltect.hotelplatform.booking.domain.model.Reservation;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.model.Stay;
import com.toltect.hotelplatform.booking.domain.model.StayStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CancelReservationUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CheckInUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CheckOutUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CreateReservationUseCase;
import com.toltect.hotelplatform.booking.domain.port.out.LoadReservationPort;
import com.toltect.hotelplatform.booking.domain.port.out.LoadStayPort;
import com.toltect.hotelplatform.booking.domain.port.out.ReservationConflictCheckPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveReservationPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveStayPort;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomAvailabilityUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class BookingApplicationService implements CreateReservationUseCase, CheckInUseCase, CheckOutUseCase, CancelReservationUseCase, BookingQueryUseCase {
    private final SaveReservationPort saveReservationPort;
    private final LoadReservationPort loadReservationPort;
    private final SaveStayPort saveStayPort;
    private final LoadStayPort loadStayPort;
    private final GuestLookupUseCase guestLookupUseCase;
    private final RoomLookupUseCase roomLookupUseCase;
    private final RoomAvailabilityUseCase roomAvailabilityUseCase;
    private final ReservationConflictCheckPort reservationConflictCheckPort;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public ReservationDto createReservation(CreateReservationCommand command) {
        guestLookupUseCase.findById(command.guestId()).orElseThrow(() -> new BusinessException("Client introuvable."));
        roomLookupUseCase.findById(command.roomId()).orElseThrow(() -> new BusinessException("Chambre introuvable."));
        if (!roomAvailabilityUseCase.isAvailable(command.roomId(), command.dateArriveePrevue(), command.dateDepartPrevue())) {
            throw new BusinessException("La chambre n'est pas exploitable actuellement.");
        }
        if (reservationConflictCheckPort.existsActiveReservationConflict(command.roomId(), command.dateArriveePrevue(), command.dateDepartPrevue())) {
            throw new BusinessException("La chambre n'est pas disponible sur la période demandée.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Reservation reservation = new Reservation(
                UuidGenerator.newUuid(),
                command.guestId(),
                command.roomId(),
                generateReservationCode(),
                now,
                command.dateArriveePrevue(),
                command.dateDepartPrevue(),
                command.nombreAdultes(),
                command.nombreEnfants(),
                ReservationStatus.CONFIRMED,
                command.montantTotal(),
                command.devise(),
                now,
                now
        );
        Reservation saved = saveReservationPort.save(reservation);
        domainEventPublisher.publish(new ReservationCreatedEvent(saved.id(), saved.guestId(), saved.roomId(), Instant.now()));
        return BookingMapper.toDto(saved);
    }

    @Override
    public StayDto checkIn(UUID reservationId) {
        Reservation reservation = loadReservationPort.loadById(reservationId)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        if (reservation.statut() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Impossible de faire le check-in d'une réservation annulée.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Stay stay = new Stay(UuidGenerator.newUuid(), reservation.id(), now, null, StayStatus.IN_PROGRESS, now, now);
        Stay saved = saveStayPort.save(stay);
        saveReservationPort.save(new Reservation(reservation.id(), reservation.guestId(), reservation.roomId(),
                reservation.codeReservation(), reservation.dateReservation(), reservation.dateArriveePrevue(),
                reservation.dateDepartPrevue(), reservation.nombreAdultes(), reservation.nombreEnfants(),
                ReservationStatus.CHECKED_IN, reservation.montantTotal(), reservation.devise(),
                reservation.createdAt(), now));
        domainEventPublisher.publish(new GuestCheckedInEvent(saved.id(), reservation.id(), Instant.now()));
        return BookingMapper.toDto(saved);
    }

    @Override
    public StayDto checkOut(UUID reservationId) {
        Reservation reservation = loadReservationPort.loadById(reservationId)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        Stay stay = loadStayPort.loadByReservationId(reservationId)
                .orElseThrow(() -> new BusinessException("Séjour introuvable — le check-in n'a pas eu lieu."));
        if (stay.statut() != StayStatus.IN_PROGRESS) {
            throw new BusinessException("Le séjour n'est pas en cours.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Stay completed = new Stay(stay.id(), stay.reservationId(), stay.dateCheckInReelle(), now, StayStatus.COMPLETED, stay.createdAt(), now);
        Stay saved = saveStayPort.save(completed);
        saveReservationPort.save(new Reservation(reservation.id(), reservation.guestId(), reservation.roomId(),
                reservation.codeReservation(), reservation.dateReservation(), reservation.dateArriveePrevue(),
                reservation.dateDepartPrevue(), reservation.nombreAdultes(), reservation.nombreEnfants(),
                ReservationStatus.CHECKED_OUT, reservation.montantTotal(), reservation.devise(),
                reservation.createdAt(), now));
        domainEventPublisher.publish(new GuestCheckedOutEvent(saved.id(), reservation.id(), Instant.now()));
        return BookingMapper.toDto(saved);
    }

    @Override
    public ReservationDto cancelReservation(UUID reservationId) {
        Reservation reservation = loadReservationPort.loadById(reservationId)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        if (reservation.statut() == ReservationStatus.CHECKED_IN || reservation.statut() == ReservationStatus.CHECKED_OUT) {
            throw new BusinessException("Impossible d'annuler une réservation déjà en cours ou terminée.");
        }
        if (reservation.statut() == ReservationStatus.CANCELLED) {
            throw new BusinessException("La réservation est déjà annulée.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Reservation cancelled = new Reservation(reservation.id(), reservation.guestId(), reservation.roomId(),
                reservation.codeReservation(), reservation.dateReservation(), reservation.dateArriveePrevue(),
                reservation.dateDepartPrevue(), reservation.nombreAdultes(), reservation.nombreEnfants(),
                ReservationStatus.CANCELLED, reservation.montantTotal(), reservation.devise(),
                reservation.createdAt(), now);
        Reservation saved = saveReservationPort.save(cancelled);
        domainEventPublisher.publish(new ReservationCancelledEvent(saved.id(), saved.guestId(), saved.roomId(), Instant.now()));
        return BookingMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservationDto> findReservationById(UUID reservationId) {
        return loadReservationPort.loadById(reservationId).map(BookingMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto> listReservations() {
        return loadReservationPort.loadAll().stream().map(BookingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto> listReservationsByGuest(UUID guestId) {
        return loadReservationPort.loadByGuestId(guestId).stream().map(BookingMapper::toDto).toList();
    }

    private String generateReservationCode() {
        return "RSV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
