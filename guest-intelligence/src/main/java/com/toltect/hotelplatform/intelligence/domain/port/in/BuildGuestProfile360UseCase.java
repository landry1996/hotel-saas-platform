package com.toltect.hotelplatform.intelligence.domain.port.in;

import com.toltect.hotelplatform.intelligence.application.dto.GuestProfile360Dto;

import java.util.UUID;

public interface BuildGuestProfile360UseCase {
    GuestProfile360Dto build(UUID guestId);
}
