package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;

import java.util.List;
import java.util.UUID;

public record TenantSummaryDto(
        UUID id,
        String code,
        String schemaName,
        String legalName,
        String publicName,
        TenantStatus status,
        String timezone,
        String locale,
        String currencyCode,
        List<TenantDomainDto> domains,
        String logoUrl,
        String logoMonoUrl,
        String faviconUrl,
        String primaryColor,
        String secondaryColor,
        String accentColor,
        String publicEmailFromName,
        String heroImageUrl,
        String loginBackgroundUrl
) {
}
