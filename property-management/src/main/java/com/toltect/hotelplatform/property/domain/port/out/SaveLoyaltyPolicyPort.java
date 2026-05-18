package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.PropertyLoyaltyPolicy;

public interface SaveLoyaltyPolicyPort {
    PropertyLoyaltyPolicy save(PropertyLoyaltyPolicy policy);
}
