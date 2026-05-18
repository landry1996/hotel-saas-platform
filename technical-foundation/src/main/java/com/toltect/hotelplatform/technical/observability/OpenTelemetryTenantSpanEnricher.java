package com.toltect.hotelplatform.technical.observability;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.web.RequestContext;
import com.toltect.hotelplatform.technical.web.RequestContextHolder;
import io.opentelemetry.api.trace.Span;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class OpenTelemetryTenantSpanEnricher extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Span span = Span.current();
        if (span != null) {
            String tenantCode = TenantContextHolder.getTenantCode();
            if (tenantCode != null) { span.setAttribute("tenant.code", tenantCode); }
            String requestId = RequestContextHolder.get().map(RequestContext::requestId).orElse(null);
            if (requestId != null) { span.setAttribute("request.id", requestId); }
        }
        filterChain.doFilter(request, response);
    }
}
