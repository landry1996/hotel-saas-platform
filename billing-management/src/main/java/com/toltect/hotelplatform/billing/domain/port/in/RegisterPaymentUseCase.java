package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.command.RegisterPaymentCommand;
import com.toltect.hotelplatform.billing.application.dto.PaymentDto;

public interface RegisterPaymentUseCase {
    PaymentDto register(RegisterPaymentCommand command);
}
