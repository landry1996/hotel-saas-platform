package com.toltect.hotelplatform.guest.application.service;

import com.toltect.hotelplatform.guest.application.command.RegisterGuestCommand;
import com.toltect.hotelplatform.guest.application.command.UpdateGuestCommand;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.application.mapper.GuestMapper;
import com.toltect.hotelplatform.guest.domain.model.Guest;
import com.toltect.hotelplatform.guest.domain.model.GuestStatus;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.guest.domain.port.in.RegisterGuestUseCase;
import com.toltect.hotelplatform.guest.domain.port.in.UpdateGuestUseCase;
import com.toltect.hotelplatform.guest.domain.port.out.LoadGuestPort;
import com.toltect.hotelplatform.guest.domain.port.out.SaveGuestPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class GuestApplicationService implements RegisterGuestUseCase, UpdateGuestUseCase, GuestLookupUseCase {
    private final SaveGuestPort saveGuestPort;
    private final LoadGuestPort loadGuestPort;

    public GuestApplicationService(SaveGuestPort saveGuestPort, LoadGuestPort loadGuestPort) {
        this.saveGuestPort = saveGuestPort;
        this.loadGuestPort = loadGuestPort;
    }

    @Override
    public GuestDto register(RegisterGuestCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        Guest guest = new Guest(
                UuidGenerator.newUuid(),
                command.nom(),
                command.prenom(),
                command.email(),
                command.telephone(),
                command.nationalite(),
                command.pieceIdentiteType(),
                command.pieceIdentiteNumero(),
                command.preferenceLangue(),
                command.notesInternes(),
                GuestStatus.ACTIVE,
                now,
                now
        );
        return GuestMapper.toDto(saveGuestPort.save(guest));
    }

    @Override
    public GuestDto update(UUID guestId, UpdateGuestCommand command) {
        Guest existing = loadGuestPort.loadById(guestId)
                .orElseThrow(() -> new NotFoundException("Client introuvable : " + guestId));
        Guest updated = new Guest(
                existing.id(),
                command.nom(),
                command.prenom(),
                command.email(),
                command.telephone(),
                command.nationalite(),
                command.pieceIdentiteType(),
                command.pieceIdentiteNumero(),
                command.preferenceLangue(),
                command.notesInternes(),
                existing.status(),
                existing.createdAt(),
                OffsetDateTime.now()
        );
        return GuestMapper.toDto(saveGuestPort.save(updated));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GuestDto> findById(UUID guestId) {
        return loadGuestPort.loadById(guestId).map(GuestMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GuestDto> findByEmail(String email) {
        return loadGuestPort.loadByEmail(email).map(GuestMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuestDto> findAll() {
        return loadGuestPort.loadAll().stream().map(GuestMapper::toDto).toList();
    }
}
