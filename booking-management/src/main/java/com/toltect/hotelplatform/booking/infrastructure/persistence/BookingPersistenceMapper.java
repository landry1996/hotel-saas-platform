package com.toltect.hotelplatform.booking.infrastructure.persistence;

import com.toltect.hotelplatform.booking.domain.model.Reservation;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.model.Stay;
import com.toltect.hotelplatform.booking.domain.model.StayStatus;
import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.ReservationJpaEntity;
import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.SejourJpaEntity;

public final class BookingPersistenceMapper {
    private BookingPersistenceMapper() {}

    public static Reservation toDomain(ReservationJpaEntity entity) {
        return new Reservation(entity.getId(), entity.getClient().getId(), entity.getChambre().getId(), entity.getCodeReservation(), entity.getDateReservation(),
                entity.getDateArriveePrevue(), entity.getDateDepartPrevue(), entity.getNombreAdultes(), entity.getNombreEnfants(),
                ReservationStatus.valueOf(entity.getStatut()), entity.getMontantTotal(), entity.getDevise(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public static Stay toDomain(SejourJpaEntity entity) {
        return new Stay(entity.getId(), entity.getReservation().getId(), entity.getDateCheckInReelle(), entity.getDateCheckOutReelle(),
                StayStatus.valueOf(entity.getStatut()), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
