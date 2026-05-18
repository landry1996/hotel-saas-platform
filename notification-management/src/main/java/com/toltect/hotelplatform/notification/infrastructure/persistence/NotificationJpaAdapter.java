package com.toltect.hotelplatform.notification.infrastructure.persistence;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.port.out.LoadNotificationPort;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationPort;
import com.toltect.hotelplatform.notification.infrastructure.persistence.repository.NotificationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationJpaAdapter implements SaveNotificationPort, LoadNotificationPort {
    private final NotificationJpaRepository notificationJpaRepository;

    public NotificationJpaAdapter(NotificationJpaRepository notificationJpaRepository) {
        this.notificationJpaRepository = notificationJpaRepository;
    }

    @Override
    public Notification save(Notification notification) {
        return NotificationPersistenceMapper.toDomain(notificationJpaRepository.save(NotificationPersistenceMapper.toEntity(notification)));
    }

    @Override
    public List<Notification> loadAll() {
        return notificationJpaRepository.findAll().stream().map(NotificationPersistenceMapper::toDomain).toList();
    }
}
