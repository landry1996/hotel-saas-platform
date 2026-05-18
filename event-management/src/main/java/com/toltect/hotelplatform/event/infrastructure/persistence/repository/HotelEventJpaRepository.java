package com.toltect.hotelplatform.event.infrastructure.persistence.repository;

import com.toltect.hotelplatform.event.infrastructure.persistence.entity.HotelEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HotelEventJpaRepository extends JpaRepository<HotelEventJpaEntity, UUID> {}
