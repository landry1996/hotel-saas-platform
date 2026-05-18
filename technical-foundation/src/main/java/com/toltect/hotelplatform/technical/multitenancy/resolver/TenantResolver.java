package com.toltect.hotelplatform.technical.multitenancy.resolver;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

public interface TenantResolver {
    Optional<TenantContext> resolve(HttpServletRequest request);
}
