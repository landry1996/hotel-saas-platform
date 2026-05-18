package com.toltect.hotelplatform.billing.application.dto;

import com.toltect.hotelplatform.billing.domain.model.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EnrichedInvoiceDto(
        // ── Champs de base (identiques à InvoiceDto) ──────────────────────────
        UUID id,
        UUID stayId,
        String invoiceNumber,
        OffsetDateTime issuedAt,
        BigDecimal amountHt,
        BigDecimal amountTva,
        BigDecimal amountTtc,
        String currency,
        InvoiceStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,

        // ── Champs enrichis (nullable si le séjour lié est introuvable) ───────
        UUID reservationId,
        UUID guestId,
        String guestFullName,
        String guestEmail,
        String roomNumber,
        String roomTypeName,
        LocalDate checkInDate,
        LocalDate checkOutDate
) {}
