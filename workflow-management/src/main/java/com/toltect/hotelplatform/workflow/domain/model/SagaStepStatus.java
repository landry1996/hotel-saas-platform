package com.toltect.hotelplatform.workflow.domain.model;

public enum SagaStepStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATED,
    COMPENSATION_FAILED
}
