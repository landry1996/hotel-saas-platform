package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.MaintenanceRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MaintenanceRequestJpaRepository extends JpaRepository<MaintenanceRequestJpaEntity, UUID> {
    List<MaintenanceRequestJpaEntity> findByRoomId(UUID roomId);
    List<MaintenanceRequestJpaEntity> findByStatus(MaintenanceStatus status);
    List<MaintenanceRequestJpaEntity> findByAssignedTechnicianId(UUID technicianId);
}
