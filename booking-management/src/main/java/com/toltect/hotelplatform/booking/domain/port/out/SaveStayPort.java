package com.toltect.hotelplatform.booking.domain.port.out;

import com.toltect.hotelplatform.booking.domain.model.Stay;

public interface SaveStayPort {
    Stay save(Stay stay);
}
