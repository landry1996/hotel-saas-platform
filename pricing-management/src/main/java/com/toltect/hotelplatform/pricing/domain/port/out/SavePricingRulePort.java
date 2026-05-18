package com.toltect.hotelplatform.pricing.domain.port.out;

import com.toltect.hotelplatform.pricing.domain.model.PricingRule;

public interface SavePricingRulePort {
    PricingRule save(PricingRule rule);
}
