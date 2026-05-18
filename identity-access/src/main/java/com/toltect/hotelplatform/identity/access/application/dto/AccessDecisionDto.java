package com.toltect.hotelplatform.identity.access.application.dto;

public record AccessDecisionDto(boolean granted, String reason) {
}
