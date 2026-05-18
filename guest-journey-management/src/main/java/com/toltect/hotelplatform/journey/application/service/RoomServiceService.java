package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.journey.application.command.PlaceRoomServiceOrderCommand;
import com.toltect.hotelplatform.journey.application.dto.RoomServiceItemDto;
import com.toltect.hotelplatform.journey.application.dto.RoomServiceOrderDto;
import com.toltect.hotelplatform.journey.domain.event.RoomServiceOrderPlacedEvent;
import com.toltect.hotelplatform.journey.domain.model.RoomServiceItem;
import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrder;
import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrderStatus;
import com.toltect.hotelplatform.journey.domain.port.in.RoomServiceUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.LoadRoomServiceOrderPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveRoomServiceOrderPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static com.toltect.hotelplatform.journey.application.service.GuestJourneyQueryService.getRoomServiceOrderDto;

@Service
@Transactional
public class RoomServiceService implements RoomServiceUseCase {

    private final SaveRoomServiceOrderPort savePort;
    private final LoadRoomServiceOrderPort loadPort;
    private final ApplicationEventPublisher eventPublisher;

    public RoomServiceService(SaveRoomServiceOrderPort savePort,
                              LoadRoomServiceOrderPort loadPort,
                              ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public RoomServiceOrderDto placeOrder(PlaceRoomServiceOrderCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        List<RoomServiceItem> items = command.items().stream()
                .map(i -> new RoomServiceItem(i.itemCode(), i.itemName(), i.quantity(), i.notes()))
                .toList();

        RoomServiceOrder order = new RoomServiceOrder(
                UUID.randomUUID(),
                command.guestId(),
                command.roomId(),
                command.reservationId(),
                items,
                RoomServiceOrderStatus.PENDING,
                command.deliveryNotes(),
                now,
                null,
                null,
                now
        );
        RoomServiceOrder saved = savePort.save(order);

        eventPublisher.publishEvent(new RoomServiceOrderPlacedEvent(
                saved.id(), saved.roomId(), saved.guestId(), saved.items().size(), Instant.now()));

        return toDto(saved);
    }

    @Override
    public RoomServiceOrderDto confirmOrder(UUID orderId) {
        return updateStatus(orderId, RoomServiceOrderStatus.CONFIRMED, false, false);
    }

    @Override
    public RoomServiceOrderDto markDelivered(UUID orderId) {
        return updateStatus(orderId, RoomServiceOrderStatus.DELIVERED, false, true);
    }

    @Override
    public RoomServiceOrderDto cancelOrder(UUID orderId) {
        return updateStatus(orderId, RoomServiceOrderStatus.CANCELLED, false, false);
    }

    private RoomServiceOrderDto updateStatus(UUID orderId, RoomServiceOrderStatus newStatus,
                                             boolean setConfirmed, boolean setDelivered) {
        RoomServiceOrder order = loadPort.loadById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        OffsetDateTime now = OffsetDateTime.now();
        RoomServiceOrder updated = new RoomServiceOrder(
                order.id(), order.guestId(), order.roomId(), order.reservationId(),
                order.items(), newStatus, order.deliveryNotes(),
                order.requestedAt(),
                newStatus == RoomServiceOrderStatus.CONFIRMED ? now : order.confirmedAt(),
                newStatus == RoomServiceOrderStatus.DELIVERED ? now : order.deliveredAt(),
                order.createdAt()
        );
        return toDto(savePort.save(updated));
    }

    private RoomServiceOrderDto toDto(RoomServiceOrder o) {
        return getRoomServiceOrderDto(o);
    }
}
