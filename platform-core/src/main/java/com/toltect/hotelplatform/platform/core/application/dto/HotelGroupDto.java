package com.toltect.hotelplatform.platform.core.application.dto;

import java.util.UUID;

public record HotelGroupDto(
        UUID id,
        String code,
        String name,
        String hqCountryCode,
        String status
) {}
