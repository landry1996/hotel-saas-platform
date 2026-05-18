package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.DomainType;
import com.toltect.hotelplatform.platform.core.domain.model.SslStatus;

import java.util.UUID;

public record TenantDomainDto(
        UUID id,
        String fqdn,
        DomainType domainType,
        boolean primary,
        boolean verified,
        SslStatus sslStatus,
        String verificationToken,
        DnsInstructionsDto dnsInstructions
) {
}
