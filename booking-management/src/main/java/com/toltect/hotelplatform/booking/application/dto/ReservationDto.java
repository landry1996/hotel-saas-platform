package com.toltect.hotelplatform.booking.application.dto;

import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservationDto(
        UUID id,
        UUID guestId,
        UUID roomId,
        String codeReservation,
        LocalDate dateArriveePrevue,
        LocalDate dateDepartPrevue,
        int nombreAdultes,
        int nombreEnfants,
        ReservationStatus statut,
        BigDecimal montantTotal,
        String devise,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
