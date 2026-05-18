package com.toltect.hotelplatform.distribution.infrastructure.channel;

import com.toltect.hotelplatform.distribution.application.dto.ChannelRateDto;
import com.toltect.hotelplatform.distribution.application.dto.ExternalReservationDto;
import com.toltect.hotelplatform.distribution.application.dto.InventoryAvailabilityDto;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;
import com.toltect.hotelplatform.distribution.domain.model.ExternalReservationStatus;
import com.toltect.hotelplatform.distribution.domain.model.SyncStatus;
import com.toltect.hotelplatform.distribution.domain.port.out.ChannelConnectivityPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Simulated Booking.com connectivity adapter.
 * Replace push/pull body with real HTTP calls once API credentials are available.
 */
@Component
public class BookingComChannelAdapter implements ChannelConnectivityPort {

    private static final Logger log = LoggerFactory.getLogger(BookingComChannelAdapter.class);
    public static final String PROVIDER_CODE = "BOOKING_COM";

    @Override
    public String providerCode() {
        return PROVIDER_CODE;
    }

    @Override
    public SyncResultDto pushInventory(List<InventoryAvailabilityDto> availability) {
        log.info("[BOOKING.COM SIM] Pushing {} inventory slots", availability.size());
        return new SyncResultDto(SyncStatus.SUCCESS, availability.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public SyncResultDto pushRates(List<ChannelRateDto> rates) {
        log.info("[BOOKING.COM SIM] Pushing {} rate entries", rates.size());
        return new SyncResultDto(SyncStatus.SUCCESS, rates.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public List<ExternalReservationDto> pullReservations(OffsetDateTime since) {
        log.info("[BOOKING.COM SIM] Pulling reservations since {}", since);
        return List.of(new ExternalReservationDto(
                UUID.randomUUID(), null,
                "BDC-" + UUID.randomUUID().toString().substring(0, 8),
                "STD", "Jean", "Dupont", "jean.dupont@example.com",
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(13),
                new BigDecimal("450.00"), "EUR", new BigDecimal("45.00"),
                ExternalReservationStatus.NEW, OffsetDateTime.now()));
    }
}
