package com.toltect.hotelplatform.notification.infrastructure.persistence;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.out.ClaimNotificationOutboxBatchPort;
import com.toltect.hotelplatform.notification.domain.port.out.LoadNotificationOutboxPort;
import com.toltect.hotelplatform.notification.domain.port.out.MarkNotificationOutboxBatchStatusPort;
import com.toltect.hotelplatform.notification.domain.port.out.MarkNotificationOutboxDeadLetterPort;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import com.toltect.hotelplatform.notification.infrastructure.persistence.repository.NotificationOutboxJpaRepository;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class NotificationOutboxJpaAdapter implements SaveNotificationOutboxPort, LoadNotificationOutboxPort, ClaimNotificationOutboxBatchPort, MarkNotificationOutboxDeadLetterPort, MarkNotificationOutboxBatchStatusPort {
    private final NotificationOutboxJpaRepository repository;

    public NotificationOutboxJpaAdapter(NotificationOutboxJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public NotificationOutboxMessage save(NotificationOutboxMessage message) {
        return NotificationOutboxPersistenceMapper.toDomain(repository.save(NotificationOutboxPersistenceMapper.toEntity(message)));
    }

    @Override
    public List<NotificationOutboxMessage> loadDispatchable(OffsetDateTime now, int limit) {
        return repository.findTop50ByStatusInAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                List.of(NotificationOutboxStatus.PENDING, NotificationOutboxStatus.RETRY_SCHEDULED), now)
                .stream().limit(limit).map(NotificationOutboxPersistenceMapper::toDomain).toList();
    }

    @Override
    public List<NotificationOutboxMessage> loadByNotificationId(UUID notificationId) {
        return repository.findByNotificationId(notificationId).stream().map(NotificationOutboxPersistenceMapper::toDomain).toList();
    }
    @Override
    public java.util.List<com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage> claimDispatchBatch(java.time.OffsetDateTime now, int batchSize) {
        return repository.claimDispatchBatch(java.util.List.of("PENDING", "RETRY_SCHEDULED"), now, batchSize).stream()
                .map(NotificationOutboxPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int markBatchStatus(List<UUID> ids, NotificationOutboxStatus status) {
        return repository.markBatchStatus(ids, status, OffsetDateTime.now());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void markDeadLetter(java.util.UUID outboxId, String reason) {
        repository.findById(outboxId).ifPresent(entity -> {
            entity.setStatus(com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus.DEAD_LETTER);
            entity.setLastError(reason);
            entity.setUpdatedAt(java.time.OffsetDateTime.now());
            repository.save(entity);
        });
    }
}

