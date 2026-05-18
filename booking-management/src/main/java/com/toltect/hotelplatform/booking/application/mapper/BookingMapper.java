package com.toltect.hotelplatform.booking.application.mapper;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.application.dto.StayDto;
import com.toltect.hotelplatform.booking.domain.model.Reservation;
import com.toltect.hotelplatform.booking.domain.model.Stay;

public final class BookingMapper {
    private BookingMapper() {}

    public static ReservationDto toDto(Reservation reservation) {
        return new ReservationDto(reservation.id(), reservation.guestId(), reservation.roomId(), reservation.codeReservation(),
                reservation.dateArriveePrevue(), reservation.dateDepartPrevue(), reservation.nombreAdultes(), reservation.nombreEnfants(),
                reservation.statut(), reservation.montantTotal(), reservation.devise(), reservation.createdAt(), reservation.updatedAt());
    }

    public static StayDto toDto(Stay stay) {
        return new StayDto(stay.id(), stay.reservationId(), stay.dateCheckInReelle(), stay.dateCheckOutReelle(), stay.statut(), stay.createdAt(), stay.updatedAt());
    }
}
