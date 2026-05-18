package com.toltect.hotelplatform.technical.multitenancy.resolver;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDirectoryService;
import com.toltect.hotelplatform.technical.security.jwt.JwtTokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

import java.util.Optional;

public class JwtTenantResolver implements TenantResolver {

    private final JwtTokenService jwtTokenService;
    private final TenantDirectoryService tenantDirectoryService;
    private final MultiTenantProperties properties;

    public JwtTenantResolver(JwtTokenService jwtTokenService,
                             TenantDirectoryService tenantDirectoryService,
                             MultiTenantProperties properties) {
        this.jwtTokenService = jwtTokenService;
        this.tenantDirectoryService = tenantDirectoryService;
        this.properties = properties;
    }

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        if (!properties.isJwtFallbackEnabled()) {
            return Optional.empty();
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return Optional.empty();
        }
        String tenantCode = jwtTokenService.extractTenantCode(authorization.substring(7));
        if (!StringUtils.hasText(tenantCode)) {
            return Optional.empty();
        }
        return tenantDirectoryService.findActiveByTenantCode(tenantCode)
                .map(descriptor -> new TenantContext(descriptor.tenantCode(), descriptor.schemaName(), TenantSource.JWT));
    }
}
