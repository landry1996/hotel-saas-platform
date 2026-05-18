package com.toltect.hotelplatform.staff.domain.port.out;

import com.toltect.hotelplatform.staff.domain.model.StaffMember;

public interface SaveStaffMemberPort {
    StaffMember save(StaffMember staffMember);
}
