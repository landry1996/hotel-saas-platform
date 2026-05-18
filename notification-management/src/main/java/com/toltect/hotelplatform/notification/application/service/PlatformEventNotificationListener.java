package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.platform.core.domain.event.SupportAccessRequestedEvent;
import com.toltect.hotelplatform.platform.core.domain.event.SupportAccessStatusChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Listens for platform-level events (support access workflow) and enqueues
 * internal notifications. Uses Spring ApplicationEvent so platform-core
 * does not need to depend on notification-management.
 */
@Component
public class PlatformEventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(PlatformEventNotificationListener.class);
    private static final String PLATFORM_ADMIN_RECIPIENT = "platform-admins";

    private final NotificationApplicationService notificationApplicationService;

    public PlatformEventNotificationListener(NotificationApplicationService notificationApplicationService) {
        this.notificationApplicationService = notificationApplicationService;
    }

    @EventListener
    public void onSupportAccessRequested(SupportAccessRequestedEvent event) {
        log.info("Support access requested: requestId={}, tenant={}, scope={}, requester={}",
                event.requestId(), event.tenantCode(), event.scope(), event.requesterEmail());

        notificationApplicationService.create(notification(
                "SUPPORT_ACCESS_REQUESTED",
                NotificationChannel.INTERNAL,
                PLATFORM_ADMIN_RECIPIENT,
                "Support access requested for tenant " + event.tenantCode(),
                buildRequestBody(event),
                event.requestId().toString()
        ));
    }

    @EventListener
    public void onSupportAccessStatusChanged(SupportAccessStatusChangedEvent event) {
        log.info("Support access status changed: requestId={}, tenant={}, status={}, actor={}",
                event.requestId(), event.tenantCode(), event.newStatus(), event.actorUserId());

        notificationApplicationService.create(notification(
                "SUPPORT_ACCESS_STATUS_CHANGED",
                NotificationChannel.INTERNAL,
                event.requesterEmail(),
                "Support access " + event.newStatus().name().toLowerCase() + " — tenant " + event.tenantCode(),
                buildStatusBody(event),
                event.requestId().toString()
        ));
    }

    private Notification notification(String type, NotificationChannel channel,
                                      String recipient, String subject, String content,
                                      String reference) {
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(UUID.randomUUID(), type, channel,
                recipient, subject, content,
                NotificationStatus.PENDING, reference, now, now);
    }

    private String buildRequestBody(SupportAccessRequestedEvent e) {
        return "User " + e.requesterEmail() + " has requested " + e.scope().name()
                + " access to tenant '" + e.tenantCode() + "'.\n"
                + "Justification: " + e.justification();
    }

    private String buildStatusBody(SupportAccessStatusChangedEvent e) {
        return "Your support access request for tenant '" + e.tenantCode() + "' has been "
                + e.newStatus().name().toLowerCase() + "."
                + (e.reviewerNote() != null ? "\nNote: " + e.reviewerNote() : "");
    }
}
