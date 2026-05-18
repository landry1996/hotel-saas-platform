package com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps;

import com.toltect.hotelplatform.billing.application.command.RefundPaymentCommand;
import com.toltect.hotelplatform.billing.domain.port.in.BillingQueryUseCase;
import com.toltect.hotelplatform.billing.domain.port.in.RefundPaymentUseCase;
import com.toltect.hotelplatform.workflow.domain.event.SagaCompensationRequiredEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class RefundPaymentStep implements SagaStep {

    private final BillingQueryUseCase billingQueryUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public RefundPaymentStep(BillingQueryUseCase billingQueryUseCase,
                              RefundPaymentUseCase refundPaymentUseCase,
                              ApplicationEventPublisher eventPublisher) {
        this.billingQueryUseCase = billingQueryUseCase;
        this.refundPaymentUseCase = refundPaymentUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public String name() { return "REFUND_PAYMENT"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID reservationId = UUID.fromString(context.get("reservationId"));

        var payments = billingQueryUseCase.listPaymentsByReservation(reservationId);
        if (payments.isEmpty()) {
            context.put("refundSkipped", "true");
            return;
        }

        // Refund the most recent payment
        var payment = payments.get(0);
        BigDecimal refundAmount = new BigDecimal(context.getOrDefault("refundAmount", payment.amount().toPlainString()));
        String reason = context.getOrDefault("cancellationReason", "Reservation cancelled");

        var refund = refundPaymentUseCase.refund(new RefundPaymentCommand(payment.id(), refundAmount, reason));
        context.put("refundId", refund.id().toString());
        context.put("refundAmount", refund.amount().toPlainString());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // A refund issued to the customer cannot be reversed programmatically.
        // Ops must manually process a reverse charge if the saga compensation requires it.
        String refundId = context.getOrDefault("refundId", "unknown");
        String refundAmount = context.getOrDefault("refundAmount", "unknown");
        eventPublisher.publishEvent(new SagaCompensationRequiredEvent(
                UUID.fromString(context.getOrDefault("sagaId", UUID.randomUUID().toString())),
                SagaType.BOOKING_CANCELLATION,
                UUID.fromString(context.get("reservationId")),
                name(),
                "Refund " + refundId + " of " + refundAmount
                        + " cannot be automatically reversed. Manual reverse charge required.",
                Map.copyOf(context),
                Instant.now()
        ));
    }
}
