package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.InventoryShareType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PropertyInventoryShareDto(
        UUID id,
        UUID sourcePropertyId,
        UUID targetPropertyId,
        String roomTypeCode,
        int allotment,
        InventoryShareType shareType,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        boolean active,
        OffsetDateTime createdAt
) {}
