package com.toltect.hotelplatform.property.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PropertyInventoryShare(
        UUID id,
        UUID sourcePropertyId,
        UUID targetPropertyId,
        String roomTypeCode,
        int allotment,
        InventoryShareType shareType,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !effectiveFrom.isAfter(today)
                && (effectiveTo == null || effectiveTo.isAfter(today));
    }
}
