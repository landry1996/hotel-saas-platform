package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.port.out.LoadPlatformUserAccountPort;
import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PlatformUserAccountAdapter implements LoadPlatformUserAccountPort {
    private final PlatformUserJpaRepository repository;

    public PlatformUserAccountAdapter(PlatformUserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<PlatformUserAccount> loadByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<PlatformUserAccount> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private PlatformUserAccount toDomain(PlatformUserJpaEntity entity) {
        return new PlatformUserAccount(entity.getId(), entity.getEmail(), entity.getPasswordHash(), entity.getStatus());
    }
}
