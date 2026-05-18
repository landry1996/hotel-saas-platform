package com.toltect.hotelplatform.workflow.domain.model;

import java.time.OffsetDateTime;

public record SagaStepRecord(
        int stepIndex,
        String stepName,
        SagaStepStatus status,
        OffsetDateTime executedAt,
        String errorMessage
) {
    public static SagaStepRecord running(int index, String name) {
        return new SagaStepRecord(index, name, SagaStepStatus.RUNNING, OffsetDateTime.now(), null);
    }

    public SagaStepRecord completed() {
        return new SagaStepRecord(stepIndex, stepName, SagaStepStatus.COMPLETED, executedAt, null);
    }

    public SagaStepRecord failed(String error) {
        return new SagaStepRecord(stepIndex, stepName, SagaStepStatus.FAILED, executedAt, error);
    }

    public SagaStepRecord compensated() {
        return new SagaStepRecord(stepIndex, stepName, SagaStepStatus.COMPENSATED, executedAt, errorMessage);
    }

    public SagaStepRecord compensationFailed(String error) {
        return new SagaStepRecord(stepIndex, stepName, SagaStepStatus.COMPENSATION_FAILED, executedAt, error);
    }
}
