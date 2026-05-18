package com.toltect.hotelplatform.workflow.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Published when a saga step cannot be automatically compensated.
 * Operations must handle this manually (re-book, reverse refund, re-credit, etc.).
 * The contextSnapshot carries all saga blackboard data at the moment of failure.
 */
public record SagaCompensationRequiredEvent(
        UUID sagaId,
        SagaType sagaType,
        UUID correlationId,
        String stepName,
        String reason,
        Map<String, String> contextSnapshot,
        Instant occurredAt
) implements DomainEvent {}
