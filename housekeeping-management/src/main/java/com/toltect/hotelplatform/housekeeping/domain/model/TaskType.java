package com.toltect.hotelplatform.housekeeping.domain.model;

public enum TaskType {
    CLEANING,       // standard daily cleaning
    DEEP_CLEANING,  // full periodic deep clean
    TURNOVER,       // post-checkout full reset
    INSPECTION,     // supervisor quality check
    SETUP           // room preparation (VIP, event)
}
