package com.toltect.hotelplatform.workflow.domain.saga.cancellation;

import com.toltect.hotelplatform.workflow.application.service.SagaRunner;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class BookingCancellationSaga {

    private final SagaRunner sagaRunner;
    private final CancelBookingStep cancelBookingStep;
    private final RefundPaymentStep refundPaymentStep;
    private final RevokePointsStep revokePointsStep;
    private final SendCancellationNotificationStep sendCancellationNotificationStep;
    private final AuditCancellationStep auditCancellationStep;

    public BookingCancellationSaga(SagaRunner sagaRunner,
                                   CancelBookingStep cancelBookingStep,
                                   RefundPaymentStep refundPaymentStep,
                                   RevokePointsStep revokePointsStep,
                                   SendCancellationNotificationStep sendCancellationNotificationStep,
                                   AuditCancellationStep auditCancellationStep) {
        this.sagaRunner = sagaRunner;
        this.cancelBookingStep = cancelBookingStep;
        this.refundPaymentStep = refundPaymentStep;
        this.revokePointsStep = revokePointsStep;
        this.sendCancellationNotificationStep = sendCancellationNotificationStep;
        this.auditCancellationStep = auditCancellationStep;
    }

    public SagaInstance start(UUID reservationId, UUID guestId,
                               String cancellationReason, int pointsEarned, String tenantCode) {
        Map<String, String> context = new HashMap<>();
        context.put("reservationId", reservationId.toString());
        context.put("guestId", guestId.toString());
        context.put("cancellationReason", cancellationReason);
        context.put("pointsEarned", String.valueOf(pointsEarned));
        context.put("tenantCode", tenantCode);

        List<SagaStep> steps = List.of(
                cancelBookingStep,
                refundPaymentStep,
                revokePointsStep,
                sendCancellationNotificationStep,
                auditCancellationStep
        );

        SagaInstance saga = SagaInstance.create(reservationId, SagaType.BOOKING_CANCELLATION, "{}");
        context.put("sagaId", saga.id().toString());

        return sagaRunner.run(saga, steps, context);
    }

    public SagaInstance resume(SagaInstance existing) {
        List<SagaStep> steps = List.of(cancelBookingStep, refundPaymentStep, revokePointsStep,
                sendCancellationNotificationStep, auditCancellationStep);
        return sagaRunner.resume(existing, steps, existing.contextJson());
    }
}
