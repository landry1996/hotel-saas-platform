package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.PropertyLoyaltyPolicy;

import java.util.List;
import java.util.UUID;

public interface LoadLoyaltyPolicyPort {
    List<PropertyLoyaltyPolicy> loadByGroupId(UUID groupId);
    List<PropertyLoyaltyPolicy> loadActiveByGroupId(UUID groupId);
}
