package com.toltect.hotelplatform.property.domain.event;

import java.time.LocalDate;
import java.util.UUID;

public record CrossPropertyInventorySignalEvent(
        UUID groupId,
        UUID sourcePropertyId,
        String sourceTenantCode,
        String roomTypeCode,
        int remainingAllotment,
        LocalDate stayDate
) {}
