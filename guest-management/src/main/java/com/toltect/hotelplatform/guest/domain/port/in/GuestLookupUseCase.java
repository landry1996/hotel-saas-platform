package com.toltect.hotelplatform.guest.domain.port.in;

import com.toltect.hotelplatform.guest.application.dto.GuestDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GuestLookupUseCase {
    Optional<GuestDto> findById(UUID guestId);
    Optional<GuestDto> findByEmail(String email);
    List<GuestDto> findAll();
}
