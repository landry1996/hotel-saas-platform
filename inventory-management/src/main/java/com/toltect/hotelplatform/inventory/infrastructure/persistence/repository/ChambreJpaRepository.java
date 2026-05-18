package com.toltect.hotelplatform.inventory.infrastructure.persistence.repository;

import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.ChambreJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChambreJpaRepository extends JpaRepository<ChambreJpaEntity, UUID> {
}
