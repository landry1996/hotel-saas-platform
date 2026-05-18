package com.toltect.hotelplatform.technical.async;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;
import java.util.Optional;

public class TenantAwareTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        Optional<TenantContext> tenantContext = TenantContextHolder.getContext();
        Map<String, String> parentMdc = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            try {
                tenantContext.ifPresent(TenantContextHolder::set);
                if (parentMdc != null) {
                    MDC.setContextMap(parentMdc);
                }
                runnable.run();
            } finally {
                TenantContextHolder.clear();
                MDC.clear();
                if (previous != null) {
                    MDC.setContextMap(previous);
                }
            }
        };
    }
}
