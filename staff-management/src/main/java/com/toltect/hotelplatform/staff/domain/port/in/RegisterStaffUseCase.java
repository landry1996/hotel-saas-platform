package com.toltect.hotelplatform.staff.domain.port.in;

import com.toltect.hotelplatform.staff.application.command.RegisterStaffCommand;
import com.toltect.hotelplatform.staff.application.dto.StaffMemberDto;

public interface RegisterStaffUseCase {
    StaffMemberDto register(RegisterStaffCommand command);
}
