package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.notification.domain.strategy.NotificationRetryStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class ExponentialBackoffNotificationRetryStrategy implements NotificationRetryStrategy {
    private static final int MAX_ATTEMPTS = 5;

    @Override
    public OffsetDateTime nextAttemptAt(int nextAttemptNumber, OffsetDateTime now) {
        long minutes = (long) Math.min(60, Math.pow(2, Math.max(0, nextAttemptNumber - 1)));
        return now.plusMinutes(minutes);
    }

    @Override
    public boolean shouldMoveToDeadLetter(int nextAttemptNumber) {
        return nextAttemptNumber > MAX_ATTEMPTS;
    }
}
