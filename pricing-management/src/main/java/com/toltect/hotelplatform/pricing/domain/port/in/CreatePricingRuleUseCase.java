package com.toltect.hotelplatform.pricing.domain.port.in;

import com.toltect.hotelplatform.pricing.application.command.CreatePricingRuleCommand;
import com.toltect.hotelplatform.pricing.application.dto.PricingRuleDto;

public interface CreatePricingRuleUseCase {
    PricingRuleDto create(CreatePricingRuleCommand command);
}
