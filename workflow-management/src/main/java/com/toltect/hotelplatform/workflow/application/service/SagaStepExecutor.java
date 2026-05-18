package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Wraps each saga step in its own independent transaction.
 * Must be a separate Spring bean so the proxy intercepts @Transactional.
 */
@Component
public class SagaStepExecutor {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void execute(SagaStep step, Map<String, String> context) {
        step.execute(context);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void compensate(SagaStep step, Map<String, String> context) {
        step.compensate(context);
    }
}
