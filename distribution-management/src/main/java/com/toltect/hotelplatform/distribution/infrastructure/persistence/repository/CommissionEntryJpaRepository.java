package com.toltect.hotelplatform.distribution.infrastructure.persistence.repository;

import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.CommissionEntryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CommissionEntryJpaRepository extends JpaRepository<CommissionEntryJpaEntity, UUID> {
    List<CommissionEntryJpaEntity> findByChannelId(UUID channelId);
}
