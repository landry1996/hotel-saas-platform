package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Refund;

public interface SaveRefundPort {
    Refund save(Refund refund);
}
