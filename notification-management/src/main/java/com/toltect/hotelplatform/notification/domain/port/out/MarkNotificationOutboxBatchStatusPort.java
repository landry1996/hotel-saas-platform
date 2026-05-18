package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;

import java.util.List;
import java.util.UUID;

public interface MarkNotificationOutboxBatchStatusPort {
    int markBatchStatus(List<UUID> ids, NotificationOutboxStatus status);
}
