package com.toltect.hotelplatform.identity.application.dto;

import java.util.List;

public record AuthTokenResponse(String token, String tokenType, String tenantCode, List<String> roles) {
}
