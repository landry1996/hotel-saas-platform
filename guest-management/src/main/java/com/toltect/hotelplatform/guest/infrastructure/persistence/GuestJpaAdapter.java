package com.toltect.hotelplatform.guest.infrastructure.persistence;

import com.toltect.hotelplatform.guest.domain.model.Guest;
import com.toltect.hotelplatform.guest.domain.port.out.LoadGuestPort;
import com.toltect.hotelplatform.guest.domain.port.out.SaveGuestPort;
import com.toltect.hotelplatform.guest.infrastructure.persistence.repository.ClientJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GuestJpaAdapter implements LoadGuestPort, SaveGuestPort {
    private final ClientJpaRepository clientJpaRepository;

    public GuestJpaAdapter(ClientJpaRepository clientJpaRepository) {
        this.clientJpaRepository = clientJpaRepository;
    }

    @Override
    public Optional<Guest> loadById(UUID guestId) {
        return clientJpaRepository.findById(guestId).map(GuestPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Guest> loadByEmail(String email) {
        return clientJpaRepository.findByEmailIgnoreCase(email).map(GuestPersistenceMapper::toDomain);
    }

    @Override
    public List<Guest> loadAll() {
        return clientJpaRepository.findAll().stream().map(GuestPersistenceMapper::toDomain).toList();
    }

    @Override
    public Guest save(Guest guest) {
        return GuestPersistenceMapper.toDomain(clientJpaRepository.save(GuestPersistenceMapper.toEntity(guest)));
    }
}
