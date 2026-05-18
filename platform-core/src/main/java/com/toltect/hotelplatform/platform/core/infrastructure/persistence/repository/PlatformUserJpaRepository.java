package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlatformUserJpaRepository extends JpaRepository<PlatformUserJpaEntity, UUID> {

    Optional<PlatformUserJpaEntity> findByEmailIgnoreCase(String email);

    Optional<PlatformUserJpaEntity> findByEmail(String email);
}
