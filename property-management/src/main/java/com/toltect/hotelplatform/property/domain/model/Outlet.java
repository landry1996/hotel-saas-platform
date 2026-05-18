package com.toltect.hotelplatform.property.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Outlet(
        UUID id,
        UUID propertyId,
        String name,
        OutletType type,
        Integer capacity,
        OutletStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static Outlet create(UUID propertyId, String name, OutletType type, Integer capacity) {
        return new Outlet(UUID.randomUUID(), propertyId, name, type, capacity,
                OutletStatus.OPEN, null, null);
    }
}
