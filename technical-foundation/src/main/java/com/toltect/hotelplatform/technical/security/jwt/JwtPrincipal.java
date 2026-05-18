package com.toltect.hotelplatform.technical.security.jwt;

import java.util.List;

public record JwtPrincipal(String subject, String email, String tenantCode, List<String> roles) {
}
