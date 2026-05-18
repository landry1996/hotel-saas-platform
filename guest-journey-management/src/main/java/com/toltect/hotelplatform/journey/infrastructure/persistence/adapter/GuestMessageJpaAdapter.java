package com.toltect.hotelplatform.journey.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.journey.domain.model.GuestMessage;
import com.toltect.hotelplatform.journey.domain.port.out.LoadGuestMessagePort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveGuestMessagePort;
import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.GuestMessageJpaEntity;
import com.toltect.hotelplatform.journey.infrastructure.persistence.repository.GuestMessageJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GuestMessageJpaAdapter implements SaveGuestMessagePort, LoadGuestMessagePort {

    private final GuestMessageJpaRepository repository;

    public GuestMessageJpaAdapter(GuestMessageJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public GuestMessage save(GuestMessage message) {
        return toDomain(repository.save(toEntity(message)));
    }

    @Override
    public Optional<GuestMessage> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<GuestMessage> loadByStayId(UUID stayId) {
        return repository.findByStayIdOrderBySentAtAsc(stayId).stream().map(this::toDomain).toList();
    }

    private GuestMessageJpaEntity toEntity(GuestMessage m) {
        GuestMessageJpaEntity e = new GuestMessageJpaEntity();
        e.setId(m.id());
        e.setGuestId(m.guestId());
        e.setStayId(m.stayId());
        e.setDirection(m.direction());
        e.setContent(m.content());
        e.setStatus(m.status());
        e.setParentMessageId(m.parentMessageId());
        e.setSentAt(m.sentAt());
        e.setReadAt(m.readAt());
        e.setCreatedAt(m.createdAt());
        return e;
    }

    private GuestMessage toDomain(GuestMessageJpaEntity e) {
        return new GuestMessage(e.getId(), e.getGuestId(), e.getStayId(), e.getDirection(),
                e.getContent(), e.getStatus(), e.getParentMessageId(), e.getSentAt(), e.getReadAt(), e.getCreatedAt());
    }
}
