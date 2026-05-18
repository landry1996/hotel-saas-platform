package com.toltect.hotelplatform.housekeeping.application.dto;

public record ChecklistItemDto(
        String code,
        String description,
        boolean passed,
        String note
) {}
