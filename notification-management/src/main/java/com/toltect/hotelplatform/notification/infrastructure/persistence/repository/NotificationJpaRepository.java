package com.toltect.hotelplatform.notification.infrastructure.persistence.repository;

import com.toltect.hotelplatform.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
}
