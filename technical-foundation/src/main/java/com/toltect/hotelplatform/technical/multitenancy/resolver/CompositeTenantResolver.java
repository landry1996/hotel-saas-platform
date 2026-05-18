package com.toltect.hotelplatform.technical.multitenancy.resolver;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Optional;

public class CompositeTenantResolver implements TenantResolver {

    private final List<TenantResolver> delegates;

    public CompositeTenantResolver(List<TenantResolver> delegates) {
        this.delegates = List.copyOf(delegates);
    }

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        return delegates.stream()
                .map(resolver -> resolver.resolve(request))
                .flatMap(Optional::stream)
                .findFirst();
    }
}
