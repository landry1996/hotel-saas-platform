package com.toltect.hotelplatform.technical.web;

import com.toltect.hotelplatform.technical.logging.TenantMdcSupport;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import com.toltect.hotelplatform.technical.multitenancy.resolver.TenantResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class TenantResolutionFilter extends OncePerRequestFilter {

    private final TenantResolver tenantResolver;
    private final MultiTenantProperties properties;

    public TenantResolutionFilter(TenantResolver tenantResolver, MultiTenantProperties properties) {
        this.tenantResolver = tenantResolver;
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            TenantContext tenantContext = tenantResolver.resolve(request)
                    .orElseGet(() -> TenantContext.platform(properties.getDefaultSchema()));
            TenantContextHolder.set(tenantContext);
            TenantMdcSupport.bind(tenantContext);
            TenantMdcSupport.ensureRequestId();
            filterChain.doFilter(request, response);
        } finally {
            TenantContextHolder.clear();
            TenantMdcSupport.clear();
        }
    }
}
