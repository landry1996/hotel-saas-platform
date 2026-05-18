package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Payment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadPaymentPort {
    List<Payment> loadByReservationId(UUID reservationId);
    Optional<Payment> loadById(UUID paymentId);
}
