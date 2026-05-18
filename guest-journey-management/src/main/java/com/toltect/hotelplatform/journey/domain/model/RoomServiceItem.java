package com.toltect.hotelplatform.journey.domain.model;

public record RoomServiceItem(
        String itemCode,
        String itemName,
        int quantity,
        String notes
) {}
