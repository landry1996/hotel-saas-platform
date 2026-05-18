package com.toltect.hotelplatform.technical.observability;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@Order(Ordered.LOWEST_PRECEDENCE - 20)
public class TenantHttpMetricsFilter extends OncePerRequestFilter {
    private final TenantMetricsService tenantMetricsService;
    private final ObservabilityProperties properties;

    public TenantHttpMetricsFilter(TenantMetricsService tenantMetricsService, ObservabilityProperties properties) {
        this.tenantMetricsService = tenantMetricsService;
        this.properties = properties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !properties.isTenantMetricsEnabled() || request.getRequestURI().startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Instant startedAt = Instant.now();
        try {
            filterChain.doFilter(request, response);
        } finally {
            String tenantCode = TenantContextHolder.getTenantCode();
            String uri = normalizeUri(request.getRequestURI());
            int status = response.getStatus();
            tenantMetricsService.countHttpRequest(tenantCode, request.getMethod(), uri, status);
            tenantMetricsService.recordHttpDuration(tenantCode, request.getMethod(), uri, status, Duration.between(startedAt, Instant.now()));
        }
    }

    private String normalizeUri(String uri) {
        List<String> patterns = properties.getLowCardinalityUriPatterns();
        for (String pattern : patterns) {
            String prefix = pattern.replace("/**", "");
            if (uri.startsWith(prefix)) {
                return pattern;
            }
        }
        return uri;
    }
}
