package com.toltect.hotelplatform.guest.infrastructure.persistence.repository;

import com.toltect.hotelplatform.guest.infrastructure.persistence.entity.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientJpaRepository extends JpaRepository<ClientJpaEntity, UUID> {
    Optional<ClientJpaEntity> findByEmailIgnoreCase(String email);
}
