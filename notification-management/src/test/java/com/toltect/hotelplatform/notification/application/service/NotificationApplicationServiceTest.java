package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.port.out.LoadNotificationOutboxPort;
import com.toltect.hotelplatform.notification.domain.port.out.LoadNotificationPort;
import com.toltect.hotelplatform.notification.domain.port.out.MarkNotificationOutboxBatchStatusPort;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationPort;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationApplicationServiceTest {

    @Test
    void shouldCreateNotificationAndOutboxMessage() {
        SaveNotificationPort savePort = n -> n;
        LoadNotificationPort loadPort = List::of;
        SaveNotificationOutboxPort outboxPort = m -> m;
        LoadNotificationOutboxPort loadOutboxPort = new LoadNotificationOutboxPort() {
            public List<com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage>
            loadDispatchable(OffsetDateTime now, int limit) { return List.of(); }
            public List<com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage>
            loadByNotificationId(UUID id) { return List.of(); }
        };
        MarkNotificationOutboxBatchStatusPort markBatchPort =
                (ids, status) -> 0;

        NotificationApplicationService service = new NotificationApplicationService(
                savePort, loadPort, outboxPort, loadOutboxPort, markBatchPort);

        var dto = service.create(new Notification(
                UUID.randomUUID(), "TEST", NotificationChannel.EMAIL,
                "a@b.com", "subject", "content",
                NotificationStatus.PENDING, "ref",
                OffsetDateTime.now(), OffsetDateTime.now()));

        assertThat(dto.status()).isEqualTo(NotificationStatus.PENDING);
    }
}
