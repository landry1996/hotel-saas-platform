package com.toltect.hotelplatform.technical.observability;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "hotelplatform.observability")
public class ObservabilityProperties {
    private boolean tenantMetricsEnabled = true;
    private List<String> lowCardinalityUriPatterns = new ArrayList<>();

    public boolean isTenantMetricsEnabled() {
        return tenantMetricsEnabled;
    }

    public void setTenantMetricsEnabled(boolean tenantMetricsEnabled) {
        this.tenantMetricsEnabled = tenantMetricsEnabled;
    }

    public List<String> getLowCardinalityUriPatterns() {
        return lowCardinalityUriPatterns;
    }

    public void setLowCardinalityUriPatterns(List<String> lowCardinalityUriPatterns) {
        this.lowCardinalityUriPatterns = lowCardinalityUriPatterns;
    }
}
