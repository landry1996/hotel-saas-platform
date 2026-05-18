package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.HotelGroup;

public interface SaveHotelGroupPort {
    HotelGroup save(HotelGroup group);
}
