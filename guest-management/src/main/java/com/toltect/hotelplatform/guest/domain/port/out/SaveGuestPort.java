package com.toltect.hotelplatform.guest.domain.port.out;

import com.toltect.hotelplatform.guest.domain.model.Guest;

public interface SaveGuestPort {
    Guest save(Guest guest);
}
