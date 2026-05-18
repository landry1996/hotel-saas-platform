package com.toltect.hotelplatform.journey.application.dto;

public record RoomServiceItemDto(
        String itemCode,
        String itemName,
        int quantity,
        String notes
) {}
