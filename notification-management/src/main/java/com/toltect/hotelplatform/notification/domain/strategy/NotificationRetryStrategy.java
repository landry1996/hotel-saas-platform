package com.toltect.hotelplatform.notification.domain.strategy;

import java.time.OffsetDateTime;

public interface NotificationRetryStrategy {
    OffsetDateTime nextAttemptAt(int nextAttemptNumber, OffsetDateTime now);
    boolean shouldMoveToDeadLetter(int nextAttemptNumber);
}
