package com.toltect.hotelplatform.distribution.infrastructure.persistence.repository;

import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.ExternalReservationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExternalReservationJpaRepository extends JpaRepository<ExternalReservationJpaEntity, UUID> {
    Optional<ExternalReservationJpaEntity> findByChannelIdAndExternalRef(UUID channelId, String externalRef);
    List<ExternalReservationJpaEntity> findByChannelId(UUID channelId);
}
