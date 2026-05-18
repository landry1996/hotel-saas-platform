package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.RateParityAlert;

public interface SaveRateParityAlertPort {
    RateParityAlert save(RateParityAlert alert);
}
