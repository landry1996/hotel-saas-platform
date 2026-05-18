package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.ExternalReservation;

public interface SaveExternalReservationPort {
    ExternalReservation save(ExternalReservation reservation);
}
