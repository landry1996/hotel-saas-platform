package com.toltect.hotelplatform.journey.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.journey.domain.model.RoomServiceItem;
import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrder;
import com.toltect.hotelplatform.journey.domain.port.out.LoadRoomServiceOrderPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveRoomServiceOrderPort;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.RoomServiceItemEmbeddable;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.RoomServiceOrderJpaEntity;
import com.toltect.hotelplatform.journey.infrastructure.persistence.repository.RoomServiceOrderJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RoomServiceOrderJpaAdapter implements SaveRoomServiceOrderPort, LoadRoomServiceOrderPort {

    private final RoomServiceOrderJpaRepository repository;

    public RoomServiceOrderJpaAdapter(RoomServiceOrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public RoomServiceOrder save(RoomServiceOrder order) {
        return toDomain(repository.save(toEntity(order)));
    }

    @Override
    public Optional<RoomServiceOrder> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<RoomServiceOrder> loadByReservationId(UUID reservationId) {
        return repository.findByReservationId(reservationId).stream().map(this::toDomain).toList();
    }

    private RoomServiceOrderJpaEntity toEntity(RoomServiceOrder o) {
        RoomServiceOrderJpaEntity e = new RoomServiceOrderJpaEntity();
        e.setId(o.id());
        e.setGuestId(o.guestId());
        e.setRoomId(o.roomId());
        e.setReservationId(o.reservationId());
        e.setItems(o.items().stream().map(i -> {
            RoomServiceItemEmbeddable emb = new RoomServiceItemEmbeddable();
            emb.setItemCode(i.itemCode());
            emb.setItemName(i.itemName());
            emb.setQuantity(i.quantity());
            emb.setNotes(i.notes());
            return emb;
        }).toList());
        e.setStatus(o.status());
        e.setDeliveryNotes(o.deliveryNotes());
        e.setRequestedAt(o.requestedAt());
        e.setConfirmedAt(o.confirmedAt());
        e.setDeliveredAt(o.deliveredAt());
        e.setCreatedAt(o.createdAt());
        return e;
    }

    private RoomServiceOrder toDomain(RoomServiceOrderJpaEntity e) {
        List<RoomServiceItem> items = e.getItems().stream()
                .map(i -> new RoomServiceItem(i.getItemCode(), i.getItemName(), i.getQuantity(), i.getNotes()))
                .toList();
        return new RoomServiceOrder(e.getId(), e.getGuestId(), e.getRoomId(), e.getReservationId(),
                items, e.getStatus(), e.getDeliveryNotes(), e.getRequestedAt(), e.getConfirmedAt(),
                e.getDeliveredAt(), e.getCreatedAt());
    }
}
