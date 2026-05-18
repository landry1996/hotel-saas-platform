package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.GuestMessage;

public interface SaveGuestMessagePort {
    GuestMessage save(GuestMessage message);
}
