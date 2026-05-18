package com.toltect.hotelplatform.serviceops.infrastructure.persistence.repository;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.infrastructure.persistence.entity.ServiceRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceRequestJpaRepository extends JpaRepository<ServiceRequestJpaEntity, UUID> {
    List<ServiceRequestJpaEntity> findByStatus(ServiceRequestStatus status);
}
