package com.toltect.hotelplatform.workflow.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.Instant;
import java.util.UUID;

public record SagaCompletedEvent(UUID sagaId, UUID correlationId, SagaType type, int totalSteps, Instant occurredAt)
        implements DomainEvent {}
