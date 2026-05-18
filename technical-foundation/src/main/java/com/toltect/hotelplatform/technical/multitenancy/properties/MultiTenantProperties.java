package com.toltect.hotelplatform.technical.multitenancy.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hotelplatform.multitenancy")
public class MultiTenantProperties {

    private String defaultSchema = "platform";
    private String tenantHeader = "X-Tenant-Code";
    private boolean headerFallbackEnabled = true;
    private boolean jwtFallbackEnabled = true;
    private boolean domainResolutionEnabled = true;

    public String getDefaultSchema() {
        return defaultSchema;
    }

    public void setDefaultSchema(String defaultSchema) {
        this.defaultSchema = defaultSchema;
    }

    public String getTenantHeader() {
        return tenantHeader;
    }

    public void setTenantHeader(String tenantHeader) {
        this.tenantHeader = tenantHeader;
    }

    public boolean isHeaderFallbackEnabled() {
        return headerFallbackEnabled;
    }

    public void setHeaderFallbackEnabled(boolean headerFallbackEnabled) {
        this.headerFallbackEnabled = headerFallbackEnabled;
    }

    public boolean isJwtFallbackEnabled() {
        return jwtFallbackEnabled;
    }

    public void setJwtFallbackEnabled(boolean jwtFallbackEnabled) {
        this.jwtFallbackEnabled = jwtFallbackEnabled;
    }

    public boolean isDomainResolutionEnabled() {
        return domainResolutionEnabled;
    }

    public void setDomainResolutionEnabled(boolean domainResolutionEnabled) {
        this.domainResolutionEnabled = domainResolutionEnabled;
    }
}
