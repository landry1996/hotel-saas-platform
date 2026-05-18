package com.toltect.hotelplatform.workflow.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaStepStatus;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.Instant;
import java.util.UUID;

public record SagaStepExecutedEvent(UUID sagaId, SagaType type, String stepName,
                                     SagaStepStatus status, Instant occurredAt) implements DomainEvent {}
