package com.toltect.hotelplatform.staff.domain.port.out;

import com.toltect.hotelplatform.staff.domain.model.StaffMember;
import com.toltect.hotelplatform.staff.domain.model.StaffRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadStaffMemberPort {
    Optional<StaffMember> loadById(UUID id);
    List<StaffMember> loadAll();
    List<StaffMember> loadByRole(StaffRole role);
}
