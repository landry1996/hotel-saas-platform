package com.toltect.hotelplatform.loyalty.domain.port.in;

import com.toltect.hotelplatform.loyalty.application.command.EnrollGuestCommand;
import com.toltect.hotelplatform.loyalty.application.dto.LoyaltyAccountDto;

public interface EnrollGuestUseCase {
    LoyaltyAccountDto enroll(EnrollGuestCommand command);
}
