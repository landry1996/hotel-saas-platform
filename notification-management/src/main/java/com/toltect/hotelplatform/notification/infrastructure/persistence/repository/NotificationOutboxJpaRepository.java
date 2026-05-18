package com.toltect.hotelplatform.notification.infrastructure.persistence.repository;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.infrastructure.persistence.entity.NotificationOutboxJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface NotificationOutboxJpaRepository extends JpaRepository<NotificationOutboxJpaEntity, UUID> {
    @Query(value = """
            select * from notification_outbox
            where status in (:statuses)
              and (next_attempt_at is null or next_attempt_at <= :now)
            order by created_at asc
            for update skip locked
            limit :batchSize
            """, nativeQuery = true)
    List<NotificationOutboxJpaEntity> claimDispatchBatch(@Param("statuses") List<String> statuses, @Param("now") OffsetDateTime now, @Param("batchSize") int batchSize);

    @Modifying
    @Query("update NotificationOutboxJpaEntity m set m.status = :status, m.updatedAt = :updatedAt where m.id in :ids")
    int markBatchStatus(@Param("ids") List<UUID> ids, @Param("status") NotificationOutboxStatus status, @Param("updatedAt") OffsetDateTime updatedAt);
    List<NotificationOutboxJpaEntity> findTop50ByStatusInAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
            List<NotificationOutboxStatus> statuses, OffsetDateTime nextAttemptAt);
    List<NotificationOutboxJpaEntity> findByNotificationId(UUID notificationId);
}
