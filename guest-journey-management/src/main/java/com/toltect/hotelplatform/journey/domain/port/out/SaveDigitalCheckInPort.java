package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckIn;

public interface SaveDigitalCheckInPort {
    DigitalCheckIn save(DigitalCheckIn checkIn);
}
