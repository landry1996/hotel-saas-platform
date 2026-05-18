package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.RefreshToken;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadRefreshTokenPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveRefreshTokenPort;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RefreshTokenJpaAdapter implements SaveRefreshTokenPort, LoadRefreshTokenPort {
    private final RefreshTokenJpaRepository repository;
    private final IdentityPersistenceMapper mapper;
    public RefreshTokenJpaAdapter(RefreshTokenJpaRepository repository, IdentityPersistenceMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @Override public RefreshToken save(RefreshToken refreshToken) { return mapper.toDomain(repository.save(mapper.toEntity(refreshToken))); }
    @Override public Optional<RefreshToken> loadByTokenHash(String tokenHash) { return repository.findByTokenHash(tokenHash).map(mapper::toDomain); }
}
