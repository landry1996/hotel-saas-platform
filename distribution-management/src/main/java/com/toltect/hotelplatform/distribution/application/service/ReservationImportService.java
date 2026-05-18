package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.dto.ExternalReservationDto;
import com.toltect.hotelplatform.distribution.domain.event.ExternalReservationImportedEvent;
import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;
import com.toltect.hotelplatform.distribution.domain.model.ExternalReservation;
import com.toltect.hotelplatform.distribution.domain.model.ExternalReservationStatus;
import com.toltect.hotelplatform.distribution.domain.port.in.ImportExternalReservationUseCase;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadDistributionChannelPort;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadExternalReservationPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveExternalReservationPort;
import com.toltect.hotelplatform.distribution.infrastructure.channel.ChannelAdapterRegistry;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationImportService implements ImportExternalReservationUseCase {

    private final LoadDistributionChannelPort loadChannelPort;
    private final SaveExternalReservationPort saveReservationPort;
    private final LoadExternalReservationPort loadReservationPort;
    private final ChannelAdapterRegistry adapterRegistry;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<ExternalReservationDto> importReservations(UUID channelId) {
        DistributionChannel channel = loadChannelPort.loadById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));

        if (!adapterRegistry.hasAdapter(channel.externalCode())) {
            return List.of();
        }

        OffsetDateTime since = OffsetDateTime.now().minusDays(7);
        List<ExternalReservationDto> pulled = adapterRegistry.getAdapter(channel.externalCode())
                .pullReservations(since);

        List<ExternalReservationDto> imported = new ArrayList<>();
        for (ExternalReservationDto dto : pulled) {
            boolean alreadyExists = loadReservationPort
                    .loadByChannelAndRef(channelId, dto.externalRef()).isPresent();
            if (alreadyExists) continue;

            OffsetDateTime now = OffsetDateTime.now();
            ExternalReservation reservation = new ExternalReservation(
                    UUID.randomUUID(), channelId, dto.externalRef(), dto.roomTypeCode(),
                    dto.guestFirstName(), dto.guestLastName(), dto.guestEmail(),
                    dto.checkIn(), dto.checkOut(), dto.totalAmount(), dto.currency(),
                    dto.commissionAmount(), ExternalReservationStatus.IMPORTED, now, now, now);

            ExternalReservation saved = saveReservationPort.save(reservation);
            imported.add(toDto(saved));

            eventPublisher.publishEvent(new ExternalReservationImportedEvent(
                    saved.id(), channelId, saved.externalRef(), saved.guestEmail(), now));
        }
        return imported;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExternalReservationDto> listImported(UUID channelId) {
        return loadReservationPort.loadByChannelId(channelId).stream().map(this::toDto).toList();
    }

    private ExternalReservationDto toDto(ExternalReservation r) {
        return new ExternalReservationDto(r.id(), r.channelId(), r.externalRef(), r.roomTypeCode(),
                r.guestFirstName(), r.guestLastName(), r.guestEmail(), r.checkIn(), r.checkOut(),
                r.totalAmount(), r.currency(), r.commissionAmount(), r.status(), r.importedAt());
    }
}
