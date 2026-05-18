package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.dto.PropertyLoyaltyPolicyDto;
import com.toltect.hotelplatform.property.domain.model.CrossPropertyPolicyType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface ManageLoyaltyPolicyUseCase {
    PropertyLoyaltyPolicyDto createPolicy(UUID groupId, CrossPropertyPolicyType type,
                                          BigDecimal earnMultiplier, BigDecimal redeemMultiplier,
                                          OffsetDateTime effectiveFrom, OffsetDateTime effectiveTo);
    List<PropertyLoyaltyPolicyDto> listActivePolicies(UUID groupId);
    List<PropertyLoyaltyPolicyDto> listAllPolicies(UUID groupId);
}
