package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository;

import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.HousekeepingTaskJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HousekeepingTaskJpaRepository extends JpaRepository<HousekeepingTaskJpaEntity, UUID> {
    List<HousekeepingTaskJpaEntity> findByRoomId(UUID roomId);
    List<HousekeepingTaskJpaEntity> findByAssignedStaffId(UUID staffId);
    List<HousekeepingTaskJpaEntity> findByStatus(TaskStatus status);
}
