package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;

import java.time.OffsetDateTime;
import java.util.List;

public interface ClaimNotificationOutboxBatchPort {
    List<NotificationOutboxMessage> claimDispatchBatch(OffsetDateTime now, int batchSize);
}
