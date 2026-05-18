package com.toltect.hotelplatform.identity.access.application.dto;

import java.util.UUID;

public record TotpEnrollmentQrDto(
        UUID userId,
        String secret,
        String otpauthUri,
        String qrCodeBase64Png,
        boolean verified
) {}
