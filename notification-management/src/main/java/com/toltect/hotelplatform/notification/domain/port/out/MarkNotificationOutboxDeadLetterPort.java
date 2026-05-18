package com.toltect.hotelplatform.notification.domain.port.out;

import java.util.UUID;

public interface MarkNotificationOutboxDeadLetterPort {
    void markDeadLetter(UUID outboxId, String reason);
}
