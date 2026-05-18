package com.toltect.hotelplatform.tenant.provisioning.application.dto;

import java.util.UUID;

public record ProvisionTenantResult(
        UUID tenantId,
        String tenantCode,
        String schemaName,
        String subdomainFqdn,
        String customDomainFqdn,
        UUID ownerUserId,
        String status
) {
}
