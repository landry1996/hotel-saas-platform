package com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository;

import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.MfaEnrollmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MfaEnrollmentJpaRepository extends JpaRepository<MfaEnrollmentJpaEntity, UUID> {
}
