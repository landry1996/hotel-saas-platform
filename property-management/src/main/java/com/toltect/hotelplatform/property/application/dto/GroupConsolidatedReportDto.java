package com.toltect.hotelplatform.property.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GroupConsolidatedReportDto(
        UUID groupId,
        String groupName,
        int totalProperties,
        int activeProperties,
        int totalOutlets,
        List<PropertySummaryDto> propertySummaries,
        List<PropertyLoyaltyPolicyDto> activeLoyaltyPolicies,
        List<PropertyInventoryShareDto> activeInventoryShares,
        Instant generatedAt
) {}
