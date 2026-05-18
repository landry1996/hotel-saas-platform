package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.notification.domain.model.*;
import com.toltect.hotelplatform.notification.domain.port.out.*;
import com.toltect.hotelplatform.notification.domain.strategy.NotificationRetryStrategy;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class StrictOutboxClaimingNotificationDispatcher {
    private final ClaimNotificationOutboxBatchPort claimPort;
    private final SaveNotificationOutboxPort saveOutboxPort;
    private final MarkNotificationOutboxDeadLetterPort deadLetterPort;
    private final LoadNotificationPort loadNotificationPort;
    private final NotificationApplicationService notificationService;
    private final List<NotificationDispatchPort> dispatchPorts;
    private final NotificationRetryStrategy retryStrategy;
    private final int batchSize;

    public StrictOutboxClaimingNotificationDispatcher(ClaimNotificationOutboxBatchPort claimPort,
                                                      SaveNotificationOutboxPort saveOutboxPort,
                                                      MarkNotificationOutboxDeadLetterPort deadLetterPort,
                                                      LoadNotificationPort loadNotificationPort,
                                                      NotificationApplicationService notificationService,
                                                      List<NotificationDispatchPort> dispatchPorts,
                                                      NotificationRetryStrategy retryStrategy,
                                                      @Value("${hotel.notification.outbox.claim-batch-size:25}") int batchSize) {
        this.claimPort = claimPort;
        this.saveOutboxPort = saveOutboxPort;
        this.deadLetterPort = deadLetterPort;
        this.loadNotificationPort = loadNotificationPort;
        this.notificationService = notificationService;
        this.dispatchPorts = dispatchPorts;
        this.retryStrategy = retryStrategy;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${hotel.notification.outbox.strict-fixed-delay-ms:8000}")
    @Transactional
    public void dispatchClaimedBatch() {
        OffsetDateTime now = OffsetDateTime.now();
        for (NotificationOutboxMessage message : claimPort.claimDispatchBatch(now, batchSize)) {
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
                    deadLetterPort.markDeadLetter(message.id(), "Notification not found for outbox message");
                    continue;
                }
                boolean sent = dispatchPorts.stream()
                        .filter(port -> port.supports(notification))
                        .findFirst()
                        .map(port -> port.dispatch(notification))
                        .orElse(false);
                OffsetDateTime updatedAt = OffsetDateTime.now();
                if (sent) {
                    NotificationOutboxDispatchScheduler.saveNotification(updatedAt, notificationService, notification.id(), notification.type(), notification.channel(), notification.recipient(), notification.subject(), notification.content(), notification.reference(), notification.createdAt(), saveOutboxPort, message.id(), message.notificationId(), message.eventType(), message.channel(), message.recipient(), message.subject(), message.content(), message.tenantCode(), message.attemptCount(), message.createdAt(), message, notification);
                } else {
                    int nextAttempt = message.attemptCount() + 1;
                    if (retryStrategy.shouldMoveToDeadLetter(nextAttempt)) {
                        deadLetterPort.markDeadLetter(message.id(), "Max attempts reached");
                        notificationService.updateStatus(new Notification(notification.id(), notification.type(), notification.channel(), notification.recipient(), notification.subject(), notification.content(), NotificationStatus.FAILED, notification.reference(), notification.createdAt(), updatedAt));
                    } else {
                        saveOutboxPort.save(new NotificationOutboxMessage(message.id(), message.notificationId(), message.eventType(), message.channel(), message.recipient(), message.subject(), message.content(), message.tenantCode(), nextAttempt, retryStrategy.nextAttemptAt(nextAttempt, updatedAt), NotificationOutboxStatus.RETRY_SCHEDULED, "Dispatch provider returned false", message.createdAt(), updatedAt));
                    }
                }
            } finally {
                TenantContextHolder.clear();
            }
        }
    }
}
