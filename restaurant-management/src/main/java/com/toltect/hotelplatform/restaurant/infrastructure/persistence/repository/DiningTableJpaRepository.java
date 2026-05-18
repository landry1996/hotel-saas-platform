package com.toltect.hotelplatform.restaurant.infrastructure.persistence.repository;

import com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity.DiningTableJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DiningTableJpaRepository extends JpaRepository<DiningTableJpaEntity, UUID> {}
