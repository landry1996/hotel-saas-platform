package com.toltect.hotelplatform.workflow.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.Instant;
import java.util.UUID;

public record SagaFailedEvent(UUID sagaId, UUID correlationId, SagaType type, String failedStep,
                               String errorMessage, Instant occurredAt) implements DomainEvent {}
