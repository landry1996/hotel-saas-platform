package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.PropertyStatus;

import java.util.List;
import java.util.UUID;

public record PropertySummaryDto(
        UUID propertyId,
        String propertyCode,
        String name,
        String countryCode,
        String city,
        int starRating,
        PropertyStatus status,
        int outletCount,
        List<OutletDto> outlets
) {}
