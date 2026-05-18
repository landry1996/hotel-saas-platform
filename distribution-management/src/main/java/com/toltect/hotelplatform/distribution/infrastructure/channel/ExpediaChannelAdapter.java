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
 * Simulated Expedia connectivity adapter.
 * Replace push/pull body with real EPS (Expedia Partner Solutions) API calls.
 */
@Component
public class ExpediaChannelAdapter implements ChannelConnectivityPort {

    private static final Logger log = LoggerFactory.getLogger(ExpediaChannelAdapter.class);
    public static final String PROVIDER_CODE = "EXPEDIA";

    @Override
    public String providerCode() {
        return PROVIDER_CODE;
    }

    @Override
    public SyncResultDto pushInventory(List<InventoryAvailabilityDto> availability) {
        log.info("[EXPEDIA SIM] Pushing {} inventory slots", availability.size());
        return new SyncResultDto(SyncStatus.SUCCESS, availability.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public SyncResultDto pushRates(List<ChannelRateDto> rates) {
        log.info("[EXPEDIA SIM] Pushing {} rate entries", rates.size());
        return new SyncResultDto(SyncStatus.SUCCESS, rates.size(), 0, List.of(), OffsetDateTime.now());
    }

    @Override
    public List<ExternalReservationDto> pullReservations(OffsetDateTime since) {
        log.info("[EXPEDIA SIM] Pulling reservations since {}", since);
        return List.of(new ExternalReservationDto(
                UUID.randomUUID(), null,
                "EXP-" + UUID.randomUUID().toString().substring(0, 8),
                "DLX", "Maria", "Silva", "maria.silva@example.com",
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(8),
                new BigDecimal("720.00"), "EUR", new BigDecimal("108.00"),
                ExternalReservationStatus.NEW, OffsetDateTime.now()));
    }
}
