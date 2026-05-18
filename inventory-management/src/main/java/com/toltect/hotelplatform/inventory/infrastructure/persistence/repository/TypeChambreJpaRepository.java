package com.toltect.hotelplatform.inventory.infrastructure.persistence.repository;

import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.TypeChambreJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TypeChambreJpaRepository extends JpaRepository<TypeChambreJpaEntity, UUID> {
}
