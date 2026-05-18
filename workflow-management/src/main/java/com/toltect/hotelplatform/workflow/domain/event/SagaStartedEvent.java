package com.toltect.hotelplatform.workflow.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.Instant;
import java.util.UUID;

public record SagaStartedEvent(UUID sagaId, UUID correlationId, SagaType type, Instant occurredAt)
        implements DomainEvent {}
