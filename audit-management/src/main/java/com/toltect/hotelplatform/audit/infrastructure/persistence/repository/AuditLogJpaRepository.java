package com.toltect.hotelplatform.audit.infrastructure.persistence.repository;

import com.toltect.hotelplatform.audit.infrastructure.persistence.entity.AuditLogJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogJpaEntity, UUID> {
}
