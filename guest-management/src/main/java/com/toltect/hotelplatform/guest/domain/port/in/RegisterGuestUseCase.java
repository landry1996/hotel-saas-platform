package com.toltect.hotelplatform.guest.domain.port.in;

import com.toltect.hotelplatform.guest.application.command.RegisterGuestCommand;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;

public interface RegisterGuestUseCase {
    GuestDto register(RegisterGuestCommand command);
}
