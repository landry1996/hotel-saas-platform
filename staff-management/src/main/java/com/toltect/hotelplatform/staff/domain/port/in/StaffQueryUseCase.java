package com.toltect.hotelplatform.staff.domain.port.in;

import com.toltect.hotelplatform.staff.application.dto.StaffMemberDto;
import com.toltect.hotelplatform.staff.domain.model.StaffRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StaffQueryUseCase {
    Optional<StaffMemberDto> findById(UUID id);
    List<StaffMemberDto> findAll();
    List<StaffMemberDto> findByRole(StaffRole role);
}
