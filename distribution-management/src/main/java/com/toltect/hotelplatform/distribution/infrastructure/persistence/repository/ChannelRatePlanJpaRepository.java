package com.toltect.hotelplatform.distribution.infrastructure.persistence.repository;

import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.ChannelRatePlanJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChannelRatePlanJpaRepository extends JpaRepository<ChannelRatePlanJpaEntity, UUID> {
    List<ChannelRatePlanJpaEntity> findByChannelId(UUID channelId);
}
