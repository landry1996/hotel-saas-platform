package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantBrandingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TenantBrandingJpaRepository extends JpaRepository<TenantBrandingJpaEntity, UUID> {
}
