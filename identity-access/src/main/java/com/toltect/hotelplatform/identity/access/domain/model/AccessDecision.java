package com.toltect.hotelplatform.identity.access.domain.model;

public record AccessDecision(boolean granted, String reason) {
    public static AccessDecision allow() { return new AccessDecision(true, "GRANTED"); }
    public static AccessDecision denied(String reason) { return new AccessDecision(false, reason); }
}
