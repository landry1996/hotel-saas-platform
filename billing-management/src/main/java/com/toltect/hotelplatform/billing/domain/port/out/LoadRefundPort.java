package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Refund;

import java.util.List;
import java.util.UUID;

public interface LoadRefundPort {
    List<Refund> loadByPaymentId(UUID paymentId);
}
