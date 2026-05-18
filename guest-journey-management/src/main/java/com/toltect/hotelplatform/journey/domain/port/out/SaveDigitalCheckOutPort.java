package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOut;

public interface SaveDigitalCheckOutPort {
    DigitalCheckOut save(DigitalCheckOut checkOut);
}
