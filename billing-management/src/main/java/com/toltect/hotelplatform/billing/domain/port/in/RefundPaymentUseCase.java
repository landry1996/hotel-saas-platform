package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.command.RefundPaymentCommand;
import com.toltect.hotelplatform.billing.application.dto.RefundDto;

public interface RefundPaymentUseCase {
    RefundDto refund(RefundPaymentCommand command);
}
