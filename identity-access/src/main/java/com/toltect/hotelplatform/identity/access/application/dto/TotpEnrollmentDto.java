package com.toltect.hotelplatform.identity.access.application.dto;

import java.util.UUID;

public record TotpEnrollmentDto(UUID userId, String secret, boolean verified, String otpauthUri, String qrCodeBase64) {
}
