package com.toltect.hotelplatform.journey.domain.model;

public enum DigitalCheckOutStatus {
    REQUESTED,  // guest initiated
    CONFIRMED,  // hotel confirmed, actual checkout triggered
    COMPLETED
}
