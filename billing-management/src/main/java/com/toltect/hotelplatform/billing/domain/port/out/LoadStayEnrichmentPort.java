package com.toltect.hotelplatform.billing.domain.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LoadStayEnrichmentPort {

    Map<UUID, StayEnrichment> loadByStayIds(List<UUID> stayIds);

    record StayEnrichment(
            UUID   reservationId,
            UUID   guestId,
            String guestFullName,
            String guestEmail,
            String roomNumber,
            String roomTypeName,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {}
}
