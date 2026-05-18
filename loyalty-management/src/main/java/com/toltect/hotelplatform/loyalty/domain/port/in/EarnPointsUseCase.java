package com.toltect.hotelplatform.loyalty.domain.port.in;

import com.toltect.hotelplatform.loyalty.application.command.EarnPointsCommand;
import com.toltect.hotelplatform.loyalty.application.dto.LoyaltyAccountDto;

public interface EarnPointsUseCase {
    LoyaltyAccountDto earn(EarnPointsCommand command);
}
