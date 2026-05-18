package com.toltect.hotelplatform.event.domain.port.out;

import com.toltect.hotelplatform.event.domain.model.HotelEvent;

public interface SaveHotelEventPort {
    HotelEvent save(HotelEvent event);
}
