package com.toltect.hotelplatform.workflow.domain.saga.periodclosing;

import com.toltect.hotelplatform.workflow.application.service.SagaRunner;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class PeriodClosingSaga {

    private final SagaRunner sagaRunner;
    private final ValidateInvoicesStep validateInvoicesStep;
    private final StartPeriodClosingStep startPeriodClosingStep;
    private final ExecutePeriodClosingStep executePeriodClosingStep;
    private final GenerateTrialBalanceStep generateTrialBalanceStep;
    private final SendPeriodClosingNotificationStep sendPeriodClosingNotificationStep;
    private final AuditPeriodClosingStep auditPeriodClosingStep;

    public PeriodClosingSaga(SagaRunner sagaRunner,
                             ValidateInvoicesStep validateInvoicesStep,
                             StartPeriodClosingStep startPeriodClosingStep,
                             ExecutePeriodClosingStep executePeriodClosingStep,
                             GenerateTrialBalanceStep generateTrialBalanceStep,
                             SendPeriodClosingNotificationStep sendPeriodClosingNotificationStep,
                             AuditPeriodClosingStep auditPeriodClosingStep) {
        this.sagaRunner = sagaRunner;
        this.validateInvoicesStep = validateInvoicesStep;
        this.startPeriodClosingStep = startPeriodClosingStep;
        this.executePeriodClosingStep = executePeriodClosingStep;
        this.generateTrialBalanceStep = generateTrialBalanceStep;
        this.sendPeriodClosingNotificationStep = sendPeriodClosingNotificationStep;
        this.auditPeriodClosingStep = auditPeriodClosingStep;
    }

    public SagaInstance start(UUID tenantId, UUID periodId, UUID requestedBy,
                               String periodFrom, String periodTo, String tenantCode) {
        Map<String, String> context = new HashMap<>();
        context.put("tenantId", tenantId.toString());
        context.put("periodId", periodId.toString());
        context.put("requestedBy", requestedBy.toString());
        context.put("periodFrom", periodFrom);
        context.put("periodTo", periodTo);
        context.put("tenantCode", tenantCode);

        List<SagaStep> steps = List.of(
                validateInvoicesStep,
                startPeriodClosingStep,
                executePeriodClosingStep,
                generateTrialBalanceStep,
                sendPeriodClosingNotificationStep,
                auditPeriodClosingStep
        );

        SagaInstance saga = SagaInstance.create(periodId, SagaType.PERIOD_CLOSING, "{}");
        context.put("sagaId", saga.id().toString());

        return sagaRunner.run(saga, steps, context);
    }

    public SagaInstance resume(SagaInstance existing) {
        List<SagaStep> steps = List.of(validateInvoicesStep, startPeriodClosingStep,
                executePeriodClosingStep, generateTrialBalanceStep,
                sendPeriodClosingNotificationStep, auditPeriodClosingStep);
        return sagaRunner.resume(existing, steps, existing.contextJson());
    }
}
