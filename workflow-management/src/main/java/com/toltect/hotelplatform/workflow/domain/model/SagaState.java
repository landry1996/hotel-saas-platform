package com.toltect.hotelplatform.workflow.domain.model;

public enum SagaState {
    STARTED,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATED
}
