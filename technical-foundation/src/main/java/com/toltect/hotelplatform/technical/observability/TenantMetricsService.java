package com.toltect.hotelplatform.technical.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class TenantMetricsService {
    private final MeterRegistry meterRegistry;

    public TenantMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void countHttpRequest(String tenantCode, String method, String uri, int status) {
        Counter.builder("hotelplatform.http.requests")
                .tag("tenant", tenantCode == null ? "unknown" : tenantCode)
                .tag("method", method)
                .tag("uri", uri)
                .tag("status", Integer.toString(status))
                .register(meterRegistry)
                .increment();
    }

    public void recordHttpDuration(String tenantCode, String method, String uri, int status, Duration duration) {
        Timer.builder("hotelplatform.http.request.duration")
                .tag("tenant", tenantCode == null ? "unknown" : tenantCode)
                .tag("method", method)
                .tag("uri", uri)
                .tag("status", Integer.toString(status))
                .register(meterRegistry)
                .record(duration);
    }

    public void countDomainEvent(String tenantCode, String eventType) {
        Counter.builder("hotelplatform.domain.events")
                .tag("tenant", tenantCode == null ? "unknown" : tenantCode)
                .tag("event_type", eventType)
                .register(meterRegistry)
                .increment();
    }
}
