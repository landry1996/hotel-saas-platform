package com.toltect.hotelplatform.booking.application.service;

import com.toltect.hotelplatform.booking.application.command.CreateReservationCommand;
import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.application.dto.StayDto;
import com.toltect.hotelplatform.booking.domain.model.Reservation;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.model.Stay;
import com.toltect.hotelplatform.booking.domain.model.StayStatus;
import com.toltect.hotelplatform.booking.domain.port.out.LoadReservationPort;
import com.toltect.hotelplatform.booking.domain.port.out.LoadStayPort;
import com.toltect.hotelplatform.booking.domain.port.out.ReservationConflictCheckPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveReservationPort;
import com.toltect.hotelplatform.booking.domain.port.out.SaveStayPort;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.domain.model.GuestStatus;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomAvailabilityUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingApplicationServiceTest {

    private BookingApplicationService service;
    private InMemoryReservationPort reservationPort;
    private InMemoryStayPort stayPort;
    private RecordingEventPublisher eventPublisher;

    private final UUID guestId = UUID.randomUUID();
    private final UUID roomId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        reservationPort = new InMemoryReservationPort();
        stayPort = new InMemoryStayPort();
        eventPublisher = new RecordingEventPublisher();
        service = new BookingApplicationService(
                reservationPort, reservationPort,
                stayPort, stayPort,
                stubGuestLookup(), stubRoomLookup(),
                (rId, from, to) -> true,    // room available
                (rId, from, to) -> false,   // no conflicts
                eventPublisher
        );
    }

    // ---- createReservation ----

    @Test
    void createReservation_returns_dto_with_code() {
        ReservationDto dto = service.createReservation(makeCommand());
        assertThat(dto.codeReservation()).startsWith("RSV-");
        assertThat(dto.statut()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(eventPublisher.events()).hasSize(1);
    }

    @Test
    void createReservation_rejects_when_room_unavailable() {
        BookingApplicationService svc = new BookingApplicationService(
                reservationPort, reservationPort, stayPort, stayPort,
                stubGuestLookup(), stubRoomLookup(),
                (rId, from, to) -> true,    // room available
                (rId, from, to) -> true,    // conflict
                eventPublisher
        );
        assertThatThrownBy(() -> svc.createReservation(makeCommand()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("disponible");
    }

    // ---- checkIn ----

    @Test
    void checkIn_creates_in_progress_stay() {
        ReservationDto res = service.createReservation(makeCommand());
        StayDto stay = service.checkIn(res.id());
        assertThat(stay.statut()).isEqualTo(StayStatus.IN_PROGRESS);
        assertThat(stay.dateCheckInReelle()).isNotNull();
        assertThat(stay.dateCheckOutReelle()).isNull();
        assertThat(eventPublisher.events()).hasSize(2);
    }

    @Test
    void checkIn_marks_reservation_as_checked_in() {
        ReservationDto res = service.createReservation(makeCommand());
        service.checkIn(res.id());
        Reservation updated = reservationPort.store.get(res.id());
        assertThat(updated.statut()).isEqualTo(ReservationStatus.CHECKED_IN);
    }

    @Test
    void checkIn_rejected_for_cancelled_reservation() {
        ReservationDto res = service.createReservation(makeCommand());
        service.cancelReservation(res.id());
        assertThatThrownBy(() -> service.checkIn(res.id()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("annulée");
    }

    // ---- checkOut ----

    @Test
    void checkOut_completes_stay() {
        ReservationDto res = service.createReservation(makeCommand());
        service.checkIn(res.id());
        StayDto stay = service.checkOut(res.id());
        assertThat(stay.statut()).isEqualTo(StayStatus.COMPLETED);
        assertThat(stay.dateCheckOutReelle()).isNotNull();
    }

    @Test
    void checkOut_marks_reservation_as_checked_out() {
        ReservationDto res = service.createReservation(makeCommand());
        service.checkIn(res.id());
        service.checkOut(res.id());
        assertThat(reservationPort.store.get(res.id()).statut()).isEqualTo(ReservationStatus.CHECKED_OUT);
    }

    @Test
    void checkOut_fails_without_check_in() {
        ReservationDto res = service.createReservation(makeCommand());
        assertThatThrownBy(() -> service.checkOut(res.id()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("check-in");
    }

    // ---- cancelReservation ----

    @Test
    void cancelReservation_changes_status_to_cancelled() {
        ReservationDto res = service.createReservation(makeCommand());
        ReservationDto cancelled = service.cancelReservation(res.id());
        assertThat(cancelled.statut()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(eventPublisher.events()).hasSize(2);
    }

    @Test
    void cancelReservation_rejects_double_cancel() {
        ReservationDto res = service.createReservation(makeCommand());
        service.cancelReservation(res.id());
        assertThatThrownBy(() -> service.cancelReservation(res.id()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("déjà annulée");
    }

    @Test
    void cancelReservation_rejects_checked_in() {
        ReservationDto res = service.createReservation(makeCommand());
        service.checkIn(res.id());
        assertThatThrownBy(() -> service.cancelReservation(res.id()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("en cours");
    }

    // ---- helpers ----

    private CreateReservationCommand makeCommand() {
        return new CreateReservationCommand(guestId, roomId,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3),
                2, 0, BigDecimal.valueOf(300), "MUR");
    }

    private GuestLookupUseCase stubGuestLookup() {
        return new GuestLookupUseCase() {
            @Override public Optional<GuestDto> findById(UUID id) {
                return Optional.of(new GuestDto(id, "Test", "Guest", "t@t.com", null, null, null, null, null, null, GuestStatus.ACTIVE, OffsetDateTime.now(), OffsetDateTime.now()));
            }
            @Override public Optional<GuestDto> findByEmail(String email) { return Optional.empty(); }
            @Override public List<GuestDto> findAll() { return List.of(); }
        };
    }

    private RoomLookupUseCase stubRoomLookup() {
        return new RoomLookupUseCase() {
            @Override public Optional<RoomDto> findById(UUID id) {
                return Optional.of(new RoomDto(id, UUID.randomUUID(), "101", 1, null, RoomStatus.AVAILABLE, OffsetDateTime.now(), OffsetDateTime.now()));
            }
            @Override public List<RoomDto> findAll() { return List.of(); }
        };
    }

    // ---- in-memory doubles ----

    static class InMemoryReservationPort implements SaveReservationPort, LoadReservationPort {
        final Map<UUID, Reservation> store = new LinkedHashMap<>();

        @Override public Reservation save(Reservation r) { store.put(r.id(), r); return r; }
        @Override public Optional<Reservation> loadById(UUID id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Reservation> loadAll() { return List.copyOf(store.values()); }
        @Override public List<Reservation> loadByGuestId(UUID guestId) {
            return store.values().stream().filter(r -> guestId.equals(r.guestId())).toList();
        }
    }

    static class InMemoryStayPort implements SaveStayPort, LoadStayPort {
        private final Map<UUID, Stay> byId = new LinkedHashMap<>();
        private final Map<UUID, Stay> byReservation = new LinkedHashMap<>();

        @Override public Stay save(Stay s) { byId.put(s.id(), s); byReservation.put(s.reservationId(), s); return s; }
        @Override public Optional<Stay> loadByReservationId(UUID reservationId) { return Optional.ofNullable(byReservation.get(reservationId)); }
    }

    static class RecordingEventPublisher implements DomainEventPublisher {
        private final List<DomainEvent> events = new ArrayList<>();
        @Override public void publish(DomainEvent event) { events.add(event); }
        List<DomainEvent> events() { return events; }
    }
}
