package com.toltect.hotelplatform.housekeeping.domain.model;

public enum ReadinessStatus {
    DIRTY,       // post-checkout, needs cleaning
    CLEANING,    // housekeeper assigned/working
    INSPECTING,  // cleaning done, pending inspection
    READY,       // passed inspection, available to book
    OUT_OF_ORDER,
    BLOCKED      // maintenance issue
}
