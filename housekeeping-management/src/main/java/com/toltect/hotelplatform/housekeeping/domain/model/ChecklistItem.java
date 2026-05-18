package com.toltect.hotelplatform.housekeeping.domain.model;

public record ChecklistItem(
        String code,
        String description,
        boolean passed,
        String note
) {}
