package com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps;

import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class SendCancellationNotificationStep implements SagaStep {

    private final SaveNotificationOutboxPort saveNotificationOutboxPort;

    public SendCancellationNotificationStep(SaveNotificationOutboxPort saveNotificationOutboxPort) {
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
    }

    @Override
    public String name() { return "SEND_CANCELLATION_NOTIFICATION"; }

    @Override
    public void execute(Map<String, String> context) {
        String recipient = context.getOrDefault("guestEmail", context.get("guestId"));
        String reservationId = context.get("reservationId");
        String refundInfo = context.containsKey("refundAmount")
                ? " Your refund of " + context.get("refundAmount") + " will be processed shortly."
                : "";

        OffsetDateTime now = OffsetDateTime.now();
        var message = new NotificationOutboxMessage(
                UUID.randomUUID(), null,
                "RESERVATION_CANCELLED",
                NotificationChannel.EMAIL,
                recipient,
                "Your reservation has been cancelled",
                "Your reservation " + reservationId + " has been cancelled." + refundInfo,
                context.getOrDefault("tenantCode", "default"),
                0, now, NotificationOutboxStatus.PENDING, null, now, now
        );
        saveNotificationOutboxPort.save(message);
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
