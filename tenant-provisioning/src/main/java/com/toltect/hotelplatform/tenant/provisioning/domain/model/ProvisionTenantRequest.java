package com.toltect.hotelplatform.tenant.provisioning.domain.model;

import com.toltect.hotelplatform.platform.core.domain.model.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProvisionTenantRequest(
        @NotBlank @Pattern(regexp = "[a-z0-9-]{3,50}") String tenantCode,
        @NotBlank String legalName,
        @NotBlank String publicName,
        // Optional: if provided, a custom domain entry is created (unverified).
        // The platform subdomain is always generated automatically regardless.
        String primaryDomain,
        @NotBlank @Email String ownerEmail,
        @NotBlank String ownerFirstName,
        @NotBlank String ownerLastName,
        @NotBlank String ownerPhoneNumber,
        @NotBlank String ownerRawPassword,
        @NotBlank String ownerIdentityDocumentNumber,
        @NotBlank String ownerNationalityCode,
        Gender ownerGender,
        @NotBlank String ownerProfessionalActivity,
        @NotBlank String countryCode,
        String timezone,
        String locale,
        String currencyCode,
        String logoUrl,
        String logoMonoUrl,
        String faviconUrl,
        String primaryColor,
        String secondaryColor,
        String accentColor,
        String heroImageUrl,
        String loginBackgroundUrl
) {
    public boolean hasCustomDomain() {
        return primaryDomain != null && !primaryDomain.isBlank();
    }
}
