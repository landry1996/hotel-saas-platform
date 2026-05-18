package com.toltect.hotelplatform.platform.core.application.dto;

public record TenantBrandingDto(
        String logoUrl,
        String logoMonoUrl,
        String faviconUrl,
        String primaryColor,
        String secondaryColor,
        String accentColor,
        String publicEmailFromName,
        String heroImageUrl,
        String loginBackgroundUrl
) {}
