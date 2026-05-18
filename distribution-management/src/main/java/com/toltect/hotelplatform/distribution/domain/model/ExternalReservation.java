package com.toltect.hotelplatform.distribution.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ExternalReservation(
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
        OffsetDateTime importedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
