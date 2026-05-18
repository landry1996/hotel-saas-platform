package com.toltect.hotelplatform.distribution.infrastructure.persistence;

import com.toltect.hotelplatform.distribution.domain.model.ExternalReservation;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadExternalReservationPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveExternalReservationPort;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.ExternalReservationJpaEntity;
import com.toltect.hotelplatform.distribution.infrastructure.persistence.repository.ExternalReservationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DistributionSyncJpaAdapter implements SaveExternalReservationPort, LoadExternalReservationPort {

    private final ExternalReservationJpaRepository repo;

    public DistributionSyncJpaAdapter(ExternalReservationJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public ExternalReservation save(ExternalReservation r) {
        return toDomain(repo.save(toEntity(r)));
    }

    @Override
    public Optional<ExternalReservation> loadByChannelAndRef(UUID channelId, String externalRef) {
        return repo.findByChannelIdAndExternalRef(channelId, externalRef).map(this::toDomain);
    }

    @Override
    public List<ExternalReservation> loadByChannelId(UUID channelId) {
        return repo.findByChannelId(channelId).stream().map(this::toDomain).toList();
    }

    private ExternalReservation toDomain(ExternalReservationJpaEntity e) {
        return new ExternalReservation(e.getId(), e.getChannelId(), e.getExternalRef(), e.getRoomTypeCode(),
                e.getGuestFirstName(), e.getGuestLastName(), e.getGuestEmail(),
                e.getCheckIn(), e.getCheckOut(), e.getTotalAmount(), e.getCurrency(),
                e.getCommissionAmount(), e.getStatus(), e.getImportedAt(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private ExternalReservationJpaEntity toEntity(ExternalReservation r) {
        ExternalReservationJpaEntity e = new ExternalReservationJpaEntity();
        e.setId(r.id()); e.setChannelId(r.channelId()); e.setExternalRef(r.externalRef());
        e.setRoomTypeCode(r.roomTypeCode()); e.setGuestFirstName(r.guestFirstName());
        e.setGuestLastName(r.guestLastName()); e.setGuestEmail(r.guestEmail());
        e.setCheckIn(r.checkIn()); e.setCheckOut(r.checkOut());
        e.setTotalAmount(r.totalAmount()); e.setCurrency(r.currency());
        e.setCommissionAmount(r.commissionAmount()); e.setStatus(r.status());
        e.setImportedAt(r.importedAt()); e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
