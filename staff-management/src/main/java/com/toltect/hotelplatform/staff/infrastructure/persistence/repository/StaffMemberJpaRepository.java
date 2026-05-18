package com.toltect.hotelplatform.staff.infrastructure.persistence.repository;

import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import com.toltect.hotelplatform.staff.infrastructure.persistence.entity.StaffMemberJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StaffMemberJpaRepository extends JpaRepository<StaffMemberJpaEntity, UUID> {
    List<StaffMemberJpaEntity> findByRole(StaffRole role);
}
