package com.toltect.hotelplatform.technical.observability;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hotel.observability.tracing")
public class OpenTelemetryProperties {
    private boolean enabled = true;
    private String serviceName = "hotel-platform";
    private String exporterEndpoint = "http://otel-collector:4318";
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getExporterEndpoint() { return exporterEndpoint; }
    public void setExporterEndpoint(String exporterEndpoint) { this.exporterEndpoint = exporterEndpoint; }
}
