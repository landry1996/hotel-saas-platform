package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.notification.domain.model.*;
import com.toltect.hotelplatform.notification.domain.port.out.*;
import com.toltect.hotelplatform.notification.domain.strategy.NotificationRetryStrategy;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class NotificationOutboxDispatchScheduler {
    private final LoadNotificationOutboxPort loadOutboxPort;
    private final SaveNotificationOutboxPort saveOutboxPort;
    private final LoadNotificationPort loadNotificationPort;
    private final NotificationApplicationService notificationService;
    private final List<NotificationDispatchPort> dispatchPorts;
    private final NotificationRetryStrategy retryStrategy;

    public NotificationOutboxDispatchScheduler(LoadNotificationOutboxPort loadOutboxPort,
                                               SaveNotificationOutboxPort saveOutboxPort,
                                               LoadNotificationPort loadNotificationPort,
                                               NotificationApplicationService notificationService,
                                               List<NotificationDispatchPort> dispatchPorts,
                                               NotificationRetryStrategy retryStrategy) {
        this.loadOutboxPort = loadOutboxPort;
        this.saveOutboxPort = saveOutboxPort;
        this.loadNotificationPort = loadNotificationPort;
        this.notificationService = notificationService;
        this.dispatchPorts = dispatchPorts;
        this.retryStrategy = retryStrategy;
    }

    @Scheduled(fixedDelayString = "${hotel.notification.outbox.fixed-delay-ms:15000}")
    @Transactional
    public void dispatchPending() {
        OffsetDateTime now = OffsetDateTime.now();
        for (NotificationOutboxMessage message : loadOutboxPort.loadDispatchable(now, 50)) {
            try {
                if (message.tenantCode() != null) {
                    TenantContextHolder.set(new TenantContext(
                            message.tenantCode(), message.tenantCode(), TenantSource.DEFAULT));
                }
                Notification notification = loadNotificationPort.loadAll().stream()
                        .filter(n -> n.id().equals(message.notificationId()))
                        .findFirst()
                        .orElse(null);
                if (notification == null) {
                    continue;
                }
                boolean sent = dispatchPorts.stream()
                        .filter(port -> port.supports(notification))
                        .findFirst()
                        .map(port -> port.dispatch(notification))
                        .orElse(false);
                OffsetDateTime updatedAt = OffsetDateTime.now();
                if (sent) {
                    saveNotification(updatedAt, notificationService, notification.id(), notification.type(), notification.channel(), notification.recipient(), notification.subject(), notification.content(), notification.reference(), notification.createdAt(), saveOutboxPort, message.id(), message.notificationId(), message.eventType(), message.channel(), message.recipient(), message.subject(), message.content(), message.tenantCode(), message.attemptCount(), message.createdAt(), message, notification);
                } else {
                    int nextAttempt = message.attemptCount() + 1;
                    NotificationOutboxStatus status = retryStrategy.shouldMoveToDeadLetter(nextAttempt) ? NotificationOutboxStatus.DEAD_LETTER : NotificationOutboxStatus.RETRY_SCHEDULED;
                    OffsetDateTime nextAttemptAt = status == NotificationOutboxStatus.DEAD_LETTER ? null : retryStrategy.nextAttemptAt(nextAttempt, updatedAt);
                    notificationService.updateStatus(new Notification(notification.id(), notification.type(), notification.channel(), notification.recipient(),
                            notification.subject(), notification.content(), status == NotificationOutboxStatus.DEAD_LETTER ? NotificationStatus.FAILED : notification.status(),
                            notification.reference(), notification.createdAt(), updatedAt));
                    saveOutboxPort.save(new NotificationOutboxMessage(message.id(), message.notificationId(), message.eventType(), message.channel(), message.recipient(),
                            message.subject(), message.content(), message.tenantCode(), nextAttempt, nextAttemptAt, status, "Dispatch provider returned false", message.createdAt(), updatedAt));
                }
            } finally {
                TenantContextHolder.clear();
            }
        }
    }

    static void saveNotification(OffsetDateTime updatedAt, NotificationApplicationService notificationService, UUID id, String type, NotificationChannel channel, String recipient, String subject, String content, String reference, OffsetDateTime offsetDateTime, SaveNotificationOutboxPort saveOutboxPort, UUID id2, UUID uuid, String s, NotificationChannel channel2, String recipient2, String subject2, String content2, String s2, int i, OffsetDateTime offsetDateTime2, NotificationOutboxMessage message, Notification notification) {
        notificationService.updateStatus(new Notification(id, type, channel, recipient,
                subject, content, NotificationStatus.SENT, reference, offsetDateTime, updatedAt));
        saveOutboxPort.save(new NotificationOutboxMessage(id2, uuid, s, channel2, recipient2,
                subject2, content2, s2, i + 1, updatedAt, NotificationOutboxStatus.DISPATCHED, null, offsetDateTime2, updatedAt));
    }
}
