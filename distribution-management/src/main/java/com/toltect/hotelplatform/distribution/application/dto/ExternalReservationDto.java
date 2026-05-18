package com.toltect.hotelplatform.distribution.application.dto;

import com.toltect.hotelplatform.distribution.domain.model.ExternalReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ExternalReservationDto(
        UUID id,
        UUID channelId,
        String externalRef,
        String roomTypeCode,
        String guestFirstName,
        String guestLastName,
        String guestEmail,
        LocalDate checkIn,
        LocalDate checkOut,
        BigDecimal totalAmount,
        String currency,
        BigDecimal commissionAmount,
        ExternalReservationStatus status,
        OffsetDateTime importedAt
) {}
