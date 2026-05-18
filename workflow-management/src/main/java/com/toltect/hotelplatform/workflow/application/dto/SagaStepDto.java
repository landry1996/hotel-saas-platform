package com.toltect.hotelplatform.workflow.application.dto;

import com.toltect.hotelplatform.workflow.domain.model.SagaStepStatus;

import java.time.OffsetDateTime;

public record SagaStepDto(
        int stepIndex,
        String stepName,
        SagaStepStatus status,
        OffsetDateTime executedAt,
        String errorMessage
) {}
