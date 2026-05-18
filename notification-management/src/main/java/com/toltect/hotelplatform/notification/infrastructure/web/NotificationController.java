package com.toltect.hotelplatform.notification.infrastructure.web;

import com.toltect.hotelplatform.notification.application.dto.NotificationDto;
import com.toltect.hotelplatform.notification.application.dto.NotificationOutboxMessageDto;
import com.toltect.hotelplatform.notification.application.service.NotificationApplicationService;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.in.NotificationQueryUseCase;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationQueryUseCase notificationQueryUseCase;
    private final NotificationApplicationService notificationApplicationService;

    public NotificationController(NotificationQueryUseCase notificationQueryUseCase,
                                  NotificationApplicationService notificationApplicationService) {
        this.notificationQueryUseCase = notificationQueryUseCase;
        this.notificationApplicationService = notificationApplicationService;
    }

    @GetMapping
    public List<NotificationDto> listNotifications() {
        return notificationQueryUseCase.listNotifications();
    }

    @GetMapping("/{notificationId}/outbox")
    public List<NotificationOutboxMessageDto> listOutbox(@PathVariable UUID notificationId) {
        return notificationQueryUseCase.listOutboxByNotificationId(notificationId);
    }

    @PostMapping("/outbox/bulk-status")
    public int bulkUpdateOutboxStatus(@RequestParam @NotEmpty List<UUID> ids,
                                      @RequestParam NotificationOutboxStatus status) {
        return notificationApplicationService.markOutboxBatchStatus(ids, status);
    }
}
