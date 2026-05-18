package com.toltect.hotelplatform.property.application.dto;

import java.util.List;

public record GroupPortfolioDto(
        HotelGroupDto group,
        List<PropertyDto> properties,
        List<OutletDto> allOutlets,
        List<PropertyLoyaltyPolicyDto> activeLoyaltyPolicies,
        List<PropertyInventoryShareDto> activeInventoryShares
) {}
