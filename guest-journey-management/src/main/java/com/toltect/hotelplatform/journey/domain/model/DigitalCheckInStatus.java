package com.toltect.hotelplatform.journey.domain.model;

public enum DigitalCheckInStatus {
    PENDING,    // submitted by guest, awaiting hotel confirmation
    CONFIRMED,  // hotel confirmed, actual check-in triggered
    CANCELLED
}
