package com.toltect.hotelplatform.workflow.domain.saga.checkin;

import com.toltect.hotelplatform.workflow.application.service.SagaRunner;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.port.out.SaveSagaInstancePort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import com.toltect.hotelplatform.workflow.domain.saga.checkin.steps.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CheckInSaga {

    private final SagaRunner sagaRunner;
    private final SaveSagaInstancePort savePort;
    private final IssueInvoiceStep issueInvoiceStep;
    private final EarnCheckInPointsStep earnCheckInPointsStep;
    private final SendCheckInNotificationStep sendCheckInNotificationStep;
    private final AuditCheckInStep auditCheckInStep;

    public CheckInSaga(SagaRunner sagaRunner,
                       SaveSagaInstancePort savePort,
                       IssueInvoiceStep issueInvoiceStep,
                       EarnCheckInPointsStep earnCheckInPointsStep,
                       SendCheckInNotificationStep sendCheckInNotificationStep,
                       AuditCheckInStep auditCheckInStep) {
        this.sagaRunner = sagaRunner;
        this.savePort = savePort;
        this.issueInvoiceStep = issueInvoiceStep;
        this.earnCheckInPointsStep = earnCheckInPointsStep;
        this.sendCheckInNotificationStep = sendCheckInNotificationStep;
        this.auditCheckInStep = auditCheckInStep;
    }

    public SagaInstance start(UUID reservationId, UUID stayId, UUID guestId,
                               String amount, String currency, String tenantCode) {
        Map<String, String> context = new java.util.HashMap<>();
        context.put("reservationId", reservationId.toString());
        context.put("stayId", stayId.toString());
        context.put("guestId", guestId.toString());
        context.put("amount", amount);
        context.put("currency", currency);
        context.put("tenantCode", tenantCode);

        List<SagaStep> steps = List.of(
                issueInvoiceStep,
                earnCheckInPointsStep,
                sendCheckInNotificationStep,
                auditCheckInStep
        );

        SagaInstance saga = SagaInstance.create(reservationId, SagaType.CHECK_IN, "{}");
        context.put("sagaId", saga.id().toString());

        return sagaRunner.run(saga, steps, context);
    }

    public SagaInstance resume(SagaInstance existing) {
        List<SagaStep> steps = List.of(
                issueInvoiceStep, earnCheckInPointsStep,
                sendCheckInNotificationStep, auditCheckInStep);
        return sagaRunner.resume(existing, steps, existing.contextJson());
    }
}
