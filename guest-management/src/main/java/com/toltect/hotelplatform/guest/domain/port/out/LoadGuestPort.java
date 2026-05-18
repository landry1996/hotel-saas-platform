package com.toltect.hotelplatform.guest.domain.port.out;

import com.toltect.hotelplatform.guest.domain.model.Guest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadGuestPort {
    Optional<Guest> loadById(UUID guestId);
    Optional<Guest> loadByEmail(String email);
    List<Guest> loadAll();
}
