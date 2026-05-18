package com.toltect.hotelplatform.workflow.application.dto;

import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SagaInstanceDto(
        UUID id,
        UUID correlationId,
        SagaType type,
        SagaState state,
        int currentStepIndex,
        List<SagaStepDto> steps,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
