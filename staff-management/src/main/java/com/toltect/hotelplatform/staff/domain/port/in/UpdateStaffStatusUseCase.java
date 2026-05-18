package com.toltect.hotelplatform.staff.domain.port.in;

import com.toltect.hotelplatform.staff.application.dto.StaffMemberDto;
import com.toltect.hotelplatform.staff.domain.model.StaffStatus;

import java.util.UUID;

public interface UpdateStaffStatusUseCase {
    StaffMemberDto updateStatus(UUID staffId, StaffStatus newStatus);
}
