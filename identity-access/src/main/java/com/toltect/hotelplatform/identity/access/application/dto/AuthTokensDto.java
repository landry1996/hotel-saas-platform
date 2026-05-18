package com.toltect.hotelplatform.identity.access.application.dto;

public record AuthTokensDto(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {
}
