package com.toltect.hotelplatform.distribution.application.dto;

import java.time.LocalDate;
import java.util.UUID;

public record InventoryAvailabilityDto(
        UUID roomTypeId,
        String roomTypeCode,
        LocalDate date,
        int availableRooms
) {}
