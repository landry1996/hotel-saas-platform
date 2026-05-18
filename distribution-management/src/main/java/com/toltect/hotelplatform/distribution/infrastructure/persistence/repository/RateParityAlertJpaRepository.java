package com.toltect.hotelplatform.distribution.infrastructure.persistence.repository;

import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.RateParityAlertJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RateParityAlertJpaRepository extends JpaRepository<RateParityAlertJpaEntity, UUID> {
    List<RateParityAlertJpaEntity> findByChannelId(UUID channelId);
}
