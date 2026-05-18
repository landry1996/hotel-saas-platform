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
 * Simulated Airbnb connectivity adapter.
 * Replace push/pull body with real Airbnb API v2 calls once credentials are provisioned.
 */
@Component
public class AirbnbChannelAdapter implements ChannelConnectivityPort {

    private static final Logger log = LoggerFactory.getLogger(AirbnbChannelAdapter.class);
    public static final String PROVIDER_CODE = "AIRBNB";

    @Override
    public String providerCode() {
        return PROVIDER_CODE;
    }

    @Override
    public SyncResultDto pushInventory(List<InventoryAvailabilityDto> availability) {
        log.info("[AIRBNB SIM] Pushing {} availability slots", availability.size());
        return new SyncResultDto(SyncStatus.SUCCESS, availability.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public SyncResultDto pushRates(List<ChannelRateDto> rates) {
        log.info("[AIRBNB SIM] Pushing {} price entries", rates.size());
        return new SyncResultDto(SyncStatus.SUCCESS, rates.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public List<ExternalReservationDto> pullReservations(OffsetDateTime since) {
        log.info("[AIRBNB SIM] Pulling reservations since {}", since);
        return List.of(new ExternalReservationDto(
                UUID.randomUUID(), null,
                "AIR-" + UUID.randomUUID().toString().substring(0, 8),
                "STE", "Liam", "Johnson", "liam.j@example.com",
                LocalDate.now().plusDays(20), LocalDate.now().plusDays(22),
                new BigDecimal("380.00"), "EUR", new BigDecimal("114.00"),
                ExternalReservationStatus.NEW, OffsetDateTime.now()));
    }
}
