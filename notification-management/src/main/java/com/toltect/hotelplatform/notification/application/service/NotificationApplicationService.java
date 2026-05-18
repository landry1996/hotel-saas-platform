package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.notification.application.dto.NotificationDto;
import com.toltect.hotelplatform.notification.application.dto.NotificationOutboxMessageDto;
import com.toltect.hotelplatform.notification.application.mapper.NotificationMapper;
import com.toltect.hotelplatform.notification.domain.model.*;
import com.toltect.hotelplatform.notification.domain.port.in.NotificationQueryUseCase;
import com.toltect.hotelplatform.notification.domain.port.out.*;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;

@Service
@Transactional
public class NotificationApplicationService implements NotificationQueryUseCase {
    private final SaveNotificationPort saveNotificationPort;
    private final LoadNotificationPort loadNotificationPort;
    private final SaveNotificationOutboxPort saveNotificationOutboxPort;
    private final LoadNotificationOutboxPort loadNotificationOutboxPort;
    private final MarkNotificationOutboxBatchStatusPort markBatchStatusPort;

    public NotificationApplicationService(SaveNotificationPort saveNotificationPort,
                                          LoadNotificationPort loadNotificationPort,
                                          SaveNotificationOutboxPort saveNotificationOutboxPort,
                                          LoadNotificationOutboxPort loadNotificationOutboxPort,
                                          MarkNotificationOutboxBatchStatusPort markBatchStatusPort) {
        this.saveNotificationPort = saveNotificationPort;
        this.loadNotificationPort = loadNotificationPort;
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
        this.loadNotificationOutboxPort = loadNotificationOutboxPort;
        this.markBatchStatusPort = markBatchStatusPort;
    }

    public NotificationDto create(Notification notification) {
        Notification pending = saveNotificationPort.save(notification);
        OffsetDateTime now = OffsetDateTime.now();
        saveNotificationOutboxPort.save(new NotificationOutboxMessage(
                UUID.randomUUID(), pending.id(), pending.type(), pending.channel(), pending.recipient(), pending.subject(), pending.content(),
                TenantContextHolder.getTenantCode(), 0, now, NotificationOutboxStatus.PENDING, null, now, now
        ));
        return NotificationMapper.toDto(pending);
    }

    public NotificationDto updateStatus(Notification notification) {
        return NotificationMapper.toDto(saveNotificationPort.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> listNotifications() {
        return loadNotificationPort.loadAll().stream().map(NotificationMapper::toDto).toList();
    }

    public int markOutboxBatchStatus(List<UUID> ids, NotificationOutboxStatus status) {
        return markBatchStatusPort.markBatchStatus(ids, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationOutboxMessageDto> listOutboxByNotificationId(UUID notificationId) {
        return loadNotificationOutboxPort.loadByNotificationId(notificationId).stream()
                .map(m -> new NotificationOutboxMessageDto(m.id(), m.notificationId(), m.eventType(), m.channel(),
                        m.recipient(), m.status(), m.attemptCount(), m.nextAttemptAt(), m.lastError(), m.createdAt(), m.updatedAt()))
                .toList();
    }
}
