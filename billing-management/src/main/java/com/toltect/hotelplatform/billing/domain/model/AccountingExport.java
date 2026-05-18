package com.toltect.hotelplatform.billing.domain.model;

public record AccountingExport(
        String fileName,
        String contentType,
        String payload
) {
}
