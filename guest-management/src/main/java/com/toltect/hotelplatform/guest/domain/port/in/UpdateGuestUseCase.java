package com.toltect.hotelplatform.guest.domain.port.in;

import com.toltect.hotelplatform.guest.application.command.UpdateGuestCommand;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;

import java.util.UUID;

public interface UpdateGuestUseCase {
    GuestDto update(UUID guestId, UpdateGuestCommand command);
}
