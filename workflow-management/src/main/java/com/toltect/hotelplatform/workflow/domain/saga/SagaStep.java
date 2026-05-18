package com.toltect.hotelplatform.workflow.domain.saga;

import java.util.Map;

/**
 * A single, idempotent, compensable unit of work within a saga.
 * Steps receive a mutable context map ("blackboard") to share state across steps.
 * All reads/writes use String values; steps are responsible for parsing.
 */
public interface SagaStep {
    String name();
    void execute(Map<String, String> context);
    void compensate(Map<String, String> context);
}
