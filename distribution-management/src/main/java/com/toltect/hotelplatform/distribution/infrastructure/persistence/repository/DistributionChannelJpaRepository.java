package com.toltect.hotelplatform.distribution.infrastructure.persistence.repository;

import com.toltect.hotelplatform.distribution.infrastructure.persistence.entity.DistributionChannelJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DistributionChannelJpaRepository extends JpaRepository<DistributionChannelJpaEntity, UUID> {}
