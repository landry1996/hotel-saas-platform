package com.toltect.hotelplatform.technical.multitenancy.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Configuration-based fallback implementation of {@link TenantDirectoryService}.
 * Reads tenant definitions from application.yml under {@code hotelplatform.platform.directory.tenants}.
 * Always available as a baseline; when the JPA-based implementation (in platform-core) is also present,
 * that one is marked {@code @Primary} and takes precedence.
 */
@Component("configTenantDirectoryService")
@ConfigurationProperties(prefix = "hotelplatform.platform.directory")
public class ConfigTenantDirectoryService implements TenantDirectoryService {

    private List<TenantEntry> tenants = new ArrayList<>();

    @Override
    public Optional<TenantDescriptor> findActiveByDomain(String fqdn) {
        return tenants.stream()
                .filter(TenantEntry::isActive)
                .filter(t -> fqdn != null && fqdn.equalsIgnoreCase(t.getPrimaryDomain()))
                .findFirst()
                .map(this::toDescriptor);
    }

    @Override
    public Optional<TenantDescriptor> findActiveByTenantCode(String tenantCode) {
        return tenants.stream()
                .filter(TenantEntry::isActive)
                .filter(t -> tenantCode != null && tenantCode.equals(t.getTenantCode()))
                .findFirst()
                .map(this::toDescriptor);
    }

    private TenantDescriptor toDescriptor(TenantEntry entry) {
        return new TenantDescriptor(entry.getTenantCode(), entry.getSchemaName(), entry.getPrimaryDomain(), entry.isActive());
    }

    public List<TenantEntry> getTenants() {
        return tenants;
    }

    public void setTenants(List<TenantEntry> tenants) {
        this.tenants = tenants;
    }

    public static class TenantEntry {
        private String tenantCode;
        private String schemaName;
        private String primaryDomain;
        private boolean active = true;

        public String getTenantCode() { return tenantCode; }
        public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
        public String getSchemaName() { return schemaName; }
        public void setSchemaName(String schemaName) { this.schemaName = schemaName; }
        public String getPrimaryDomain() { return primaryDomain; }
        public void setPrimaryDomain(String primaryDomain) { this.primaryDomain = primaryDomain; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }
}
