package com.toltect.hotelplatform.workflow.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record SagaInstance(
        UUID id,
        UUID correlationId,
        SagaType type,
        SagaState state,
        int currentStepIndex,
        String contextJson,
        List<SagaStepRecord> steps,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static SagaInstance create(UUID correlationId, SagaType type, String contextJson) {
        OffsetDateTime now = OffsetDateTime.now();
        return new SagaInstance(UUID.randomUUID(), correlationId, type,
                SagaState.STARTED, 0, contextJson, List.of(), now, now);
    }

    public SagaInstance withState(SagaState newState) {
        return new SagaInstance(id, correlationId, type, newState, currentStepIndex,
                contextJson, steps, createdAt, OffsetDateTime.now());
    }

    public SagaInstance withContextJson(String json) {
        return new SagaInstance(id, correlationId, type, state, currentStepIndex,
                json, steps, createdAt, OffsetDateTime.now());
    }

    public SagaInstance appendStep(SagaStepRecord step) {
        List<SagaStepRecord> updated = new ArrayList<>(steps);
        updated.add(step);
        return new SagaInstance(id, correlationId, type, state, currentStepIndex,
                contextJson, List.copyOf(updated), createdAt, OffsetDateTime.now());
    }

    public SagaInstance replaceStep(int index, SagaStepRecord step) {
        List<SagaStepRecord> updated = new ArrayList<>(steps);
        updated.set(index, step);
        return new SagaInstance(id, correlationId, type, state, currentStepIndex,
                contextJson, List.copyOf(updated), createdAt, OffsetDateTime.now());
    }

    public SagaInstance advanceTo(int stepIndex) {
        return new SagaInstance(id, correlationId, type, SagaState.IN_PROGRESS, stepIndex,
                contextJson, steps, createdAt, OffsetDateTime.now());
    }
}
