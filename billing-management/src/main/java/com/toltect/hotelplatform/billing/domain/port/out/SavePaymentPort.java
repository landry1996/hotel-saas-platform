package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Payment;

public interface SavePaymentPort {
    Payment save(Payment payment);
}
