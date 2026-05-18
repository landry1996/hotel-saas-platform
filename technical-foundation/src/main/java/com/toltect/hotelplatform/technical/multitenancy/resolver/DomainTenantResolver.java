package com.toltect.hotelplatform.technical.multitenancy.resolver;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDirectoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

import java.util.Optional;

public class DomainTenantResolver implements TenantResolver {

    private final TenantDirectoryService tenantDirectoryService;
    private final MultiTenantProperties properties;

    public DomainTenantResolver(TenantDirectoryService tenantDirectoryService, MultiTenantProperties properties) {
        this.tenantDirectoryService = tenantDirectoryService;
        this.properties = properties;
    }

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        if (!properties.isDomainResolutionEnabled()) {
            return Optional.empty();
        }
        String host = request.getServerName();
        if (!StringUtils.hasText(host)) {
            return Optional.empty();
        }
        return tenantDirectoryService.findActiveByDomain(host)
                .map(descriptor -> new TenantContext(descriptor.tenantCode(), descriptor.schemaName(), TenantSource.DOMAIN));
    }
}
