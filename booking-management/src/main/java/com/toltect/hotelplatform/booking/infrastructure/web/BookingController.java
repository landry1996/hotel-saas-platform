package com.toltect.hotelplatform.booking.infrastructure.web;

import com.toltect.hotelplatform.booking.application.command.CreateReservationCommand;
import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.application.dto.StayDto;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CancelReservationUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CheckInUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CheckOutUseCase;
import com.toltect.hotelplatform.booking.domain.port.in.CreateReservationUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final CreateReservationUseCase createReservationUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;
    private final CheckInUseCase checkInUseCase;
    private final CheckOutUseCase checkOutUseCase;
    private final CancelReservationUseCase cancelReservationUseCase;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto createReservation(@Valid @RequestBody CreateReservationCommand command) {
        return createReservationUseCase.createReservation(command);
    }

    @GetMapping
    public List<ReservationDto> listReservations(@RequestParam(required = false) UUID guestId) {
        if (guestId != null) {
            return bookingQueryUseCase.listReservationsByGuest(guestId);
        }
        return bookingQueryUseCase.listReservations();
    }

    @GetMapping("/{reservationId}")
    public ReservationDto getReservation(@PathVariable UUID reservationId) {
        return bookingQueryUseCase.findReservationById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));
    }

    @PostMapping("/{reservationId}/check-in")
    public StayDto checkIn(@PathVariable UUID reservationId) {
        return checkInUseCase.checkIn(reservationId);
    }

    @PostMapping("/{reservationId}/check-out")
    public StayDto checkOut(@PathVariable UUID reservationId) {
        return checkOutUseCase.checkOut(reservationId);
    }

    @PostMapping("/{reservationId}/cancel")
    public ReservationDto cancel(@PathVariable UUID reservationId) {
        return cancelReservationUseCase.cancelReservation(reservationId);
    }
}
