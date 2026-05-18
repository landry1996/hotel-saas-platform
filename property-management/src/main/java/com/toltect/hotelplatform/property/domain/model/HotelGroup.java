package com.toltect.hotelplatform.property.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record HotelGroup(
        UUID id,
        String code,
        String name,
        String hqCountryCode,
        GroupStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static HotelGroup create(String code, String name, String hqCountryCode) {
        return new HotelGroup(UUID.randomUUID(), code, name, hqCountryCode,
                GroupStatus.ACTIVE, null, null);
    }
}
