package com.toltect.hotelplatform.technical.multitenancy.service;

import java.util.Optional;

public interface TenantDirectoryService {

    Optional<TenantDescriptor> findActiveByDomain(String fqdn);

    Optional<TenantDescriptor> findActiveByTenantCode(String tenantCode);
}
