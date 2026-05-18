package com.toltect.hotelplatform.workflow.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toltect.hotelplatform.workflow.domain.event.SagaCompletedEvent;
import com.toltect.hotelplatform.workflow.domain.event.SagaFailedEvent;
import com.toltect.hotelplatform.workflow.domain.event.SagaStartedEvent;
import com.toltect.hotelplatform.workflow.domain.event.SagaStepExecutedEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaStepRecord;
import com.toltect.hotelplatform.workflow.domain.model.SagaStepStatus;
import com.toltect.hotelplatform.workflow.domain.port.out.SaveSagaInstancePort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core saga engine — not @Transactional so each step and each state-save
 * runs in its own committed transaction, providing saga semantics.
 */
@Component
public class SagaRunner {

    private static final Logger log = LoggerFactory.getLogger(SagaRunner.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final SagaStepExecutor stepExecutor;
    private final SaveSagaInstancePort savePort;
    private final ApplicationEventPublisher eventPublisher;

    public SagaRunner(SagaStepExecutor stepExecutor,
                      SaveSagaInstancePort savePort,
                      ApplicationEventPublisher eventPublisher) {
        this.stepExecutor = stepExecutor;
        this.savePort = savePort;
        this.eventPublisher = eventPublisher;
    }

    public SagaInstance run(SagaInstance saga, List<SagaStep> steps, Map<String, String> context) {
        SagaInstance current = savePort.save(saga.withState(SagaState.IN_PROGRESS));
        eventPublisher.publishEvent(new SagaStartedEvent(current.id(), current.correlationId(),
                current.type(), Instant.now()));

        for (int i = current.currentStepIndex(); i < steps.size(); i++) {
            SagaStep step = steps.get(i);
            SagaStepRecord running = SagaStepRecord.running(i, step.name());
            current = savePort.save(current.advanceTo(i).appendStep(running));

            try {
                stepExecutor.execute(step, context);
                current = savePort.save(
                        current.replaceStep(i, running.completed())
                               .withContextJson(serialize(context)));

                eventPublisher.publishEvent(new SagaStepExecutedEvent(
                        current.id(), current.type(), step.name(), SagaStepStatus.COMPLETED, Instant.now()));

                log.info("[SAGA {}] step '{}' completed", current.id(), step.name());

            } catch (Exception ex) {
                log.error("[SAGA {}] step '{}' failed: {}", current.id(), step.name(), ex.getMessage());
                current = savePort.save(
                        current.replaceStep(i, running.failed(ex.getMessage()))
                               .withState(SagaState.FAILED)
                               .withContextJson(serialize(context)));

                eventPublisher.publishEvent(new SagaStepExecutedEvent(
                        current.id(), current.type(), step.name(), SagaStepStatus.FAILED, Instant.now()));
                eventPublisher.publishEvent(new SagaFailedEvent(
                        current.id(), current.correlationId(), current.type(),
                        step.name(), ex.getMessage(), Instant.now()));

                current = compensate(current, steps, context, i - 1);
                return current;
            }
        }

        current = savePort.save(current.withState(SagaState.COMPLETED));
        eventPublisher.publishEvent(new SagaCompletedEvent(
                current.id(), current.correlationId(), current.type(), steps.size(), Instant.now()));
        log.info("[SAGA {}] completed successfully ({} steps)", current.id(), steps.size());
        return current;
    }

    /** Resume from a previously failed saga. */
    public SagaInstance resume(SagaInstance saga, List<SagaStep> steps, String contextJson) {
        Map<String, String> context = deserialize(contextJson);
        return run(saga, steps, context);
    }

    private SagaInstance compensate(SagaInstance saga, List<SagaStep> steps,
                                    Map<String, String> context, int fromIndex) {
        SagaInstance current = savePort.save(saga.withState(SagaState.COMPENSATING));
        log.info("[SAGA {}] starting compensation from step index {}", current.id(), fromIndex);

        for (int i = fromIndex; i >= 0; i--) {
            SagaStep step = steps.get(i);
            try {
                stepExecutor.compensate(step, context);
                current = savePort.save(current.replaceStep(i, current.steps().get(i).compensated()));
                eventPublisher.publishEvent(new SagaStepExecutedEvent(
                        current.id(), current.type(), step.name(), SagaStepStatus.COMPENSATED, Instant.now()));
                log.info("[SAGA {}] compensation of step '{}' succeeded", current.id(), step.name());
            } catch (Exception ex) {
                log.error("[SAGA {}] compensation of step '{}' failed: {}", current.id(), step.name(), ex.getMessage());
                current = savePort.save(current.replaceStep(i, current.steps().get(i).compensationFailed(ex.getMessage())));
            }
        }

        return savePort.save(current.withState(SagaState.COMPENSATED));
    }

    private String serialize(Map<String, String> context) {
        try {
            return OBJECT_MAPPER.writeValueAsString(context);
        } catch (Exception e) {
            return "{}";
        }
    }

    private Map<String, String> deserialize(String json) {
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
    }
}
