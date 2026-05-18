package com.toltect.hotelplatform.platform.core.infrastructure.persistence;

import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantDomainJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDescriptor;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDirectoryService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Primary
@ConditionalOnBean(TenantJpaRepository.class)
public class JpaTenantDirectoryService implements TenantDirectoryService {

    private final TenantDomainJpaRepository tenantDomainJpaRepository;
    private final TenantJpaRepository tenantJpaRepository;

    public JpaTenantDirectoryService(TenantDomainJpaRepository tenantDomainJpaRepository,
                                     TenantJpaRepository tenantJpaRepository) {
        this.tenantDomainJpaRepository = tenantDomainJpaRepository;
        this.tenantJpaRepository = tenantJpaRepository;
    }

    @Override
    public Optional<TenantDescriptor> findActiveByDomain(String fqdn) {
        // Only verified domains can be used for tenant resolution — prevents spoofing via unverified custom domains
        return tenantDomainJpaRepository.findByFqdnIgnoreCaseAndVerifiedTrue(fqdn)
                .map(TenantDomainJpaEntity::getTenant)
                .filter(tenant -> tenant.getStatus() == TenantStatus.ACTIVE)
                .map(this::toDescriptor);
    }

    @Override
    public Optional<TenantDescriptor> findActiveByTenantCode(String tenantCode) {
        return tenantJpaRepository.findByCode(tenantCode)
                .filter(tenant -> tenant.getStatus() == TenantStatus.ACTIVE)
                .map(this::toDescriptor);
    }

    private TenantDescriptor toDescriptor(TenantJpaEntity tenant) {
        String primaryDomain = tenant.getDomains().stream()
                .filter(TenantDomainJpaEntity::isPrimary)
                .map(TenantDomainJpaEntity::getFqdn)
                .findFirst()
                .orElse(null);
        return new TenantDescriptor(tenant.getCode(), tenant.getSchemaName(), primaryDomain, true);
    }
}
