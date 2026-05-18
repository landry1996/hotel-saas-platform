package com.toltect.hotelplatform.billing.application.dto;

public record AccountingExportDto(
        String fileName,
        String contentType,
        String payload
) {
}
