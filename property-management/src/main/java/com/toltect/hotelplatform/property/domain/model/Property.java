package com.toltect.hotelplatform.property.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Property(
        UUID id,
        UUID groupId,
        UUID tenantId,
        String propertyCode,
        String name,
        String countryCode,
        String city,
        int starRating,
        String timezone,
        PropertyStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static Property create(UUID groupId, UUID tenantId, String propertyCode,
                                  String name, String countryCode, String city,
                                  int starRating, String timezone) {
        return new Property(UUID.randomUUID(), groupId, tenantId, propertyCode,
                name, countryCode, city, starRating, timezone,
                PropertyStatus.ACTIVE, null, null);
    }

    public boolean isPartOfGroup() {
        return groupId != null;
    }
}
