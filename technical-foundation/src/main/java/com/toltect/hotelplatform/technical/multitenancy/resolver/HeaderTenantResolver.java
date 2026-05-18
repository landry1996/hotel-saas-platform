package com.toltect.hotelplatform.technical.multitenancy.resolver;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDirectoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

import java.util.Optional;

public class HeaderTenantResolver implements TenantResolver {

    private final TenantDirectoryService tenantDirectoryService;
    private final MultiTenantProperties properties;

    public HeaderTenantResolver(TenantDirectoryService tenantDirectoryService, MultiTenantProperties properties) {
        this.tenantDirectoryService = tenantDirectoryService;
        this.properties = properties;
    }

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        if (!properties.isHeaderFallbackEnabled()) {
            return Optional.empty();
        }
        String tenantCode = request.getHeader(properties.getTenantHeader());
        if (!StringUtils.hasText(tenantCode)) {
            return Optional.empty();
        }
        return tenantDirectoryService.findActiveByTenantCode(tenantCode)
                .map(descriptor -> new TenantContext(descriptor.tenantCode(), descriptor.schemaName(), TenantSource.HEADER));
    }
}
