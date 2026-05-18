package com.toltect.hotelplatform.restaurant.infrastructure.persistence.repository;

import com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity.DiningReservationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DiningReservationJpaRepository extends JpaRepository<DiningReservationJpaEntity, UUID> {}
