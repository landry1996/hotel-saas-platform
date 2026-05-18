package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.application.dto.ChannelRateDto;
import com.toltect.hotelplatform.distribution.application.dto.ExternalReservationDto;
import com.toltect.hotelplatform.distribution.application.dto.InventoryAvailabilityDto;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;

import java.time.OffsetDateTime;
import java.util.List;

public interface ChannelConnectivityPort {
    /** Unique provider identifier, e.g. "BOOKING_COM", "EXPEDIA", "AIRBNB". */
    String providerCode();
    SyncResultDto pushInventory(List<InventoryAvailabilityDto> availability);
    SyncResultDto pushRates(List<ChannelRateDto> rates);
    List<ExternalReservationDto> pullReservations(OffsetDateTime since);
}
