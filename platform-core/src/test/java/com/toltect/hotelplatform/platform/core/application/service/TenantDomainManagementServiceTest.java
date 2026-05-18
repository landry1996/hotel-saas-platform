package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.AddCustomDomainRequest;
import com.toltect.hotelplatform.platform.core.application.dto.TenantDomainDto;
import com.toltect.hotelplatform.platform.core.domain.model.DomainType;
import com.toltect.hotelplatform.platform.core.domain.model.SslStatus;
import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.DomainVerificationPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.TenantCapabilityPort;
import com.toltect.hotelplatform.platform.core.infrastructure.config.PlatformDomainProperties;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantDomainJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TenantDomainManagementServiceTest {

    @Mock private TenantJpaRepository tenantJpaRepository;
    @Mock private TenantDomainJpaRepository tenantDomainJpaRepository;
    @Mock private DomainVerificationPort domainVerificationPort;
    @Mock private TenantCapabilityPort tenantCapabilityPort;

    private TenantDomainManagementService service;

    private final UUID tenantId = UUID.randomUUID();
    private TenantJpaEntity tenant;

    @BeforeEach
    void setUp() {
        PlatformDomainProperties props = new PlatformDomainProperties();
        props.setBaseDomain("hotelplatform.local");
        props.setCustomDomainCnameTarget("cname.hotelplatform.local");
        props.setVerificationTxtPrefix("_hotelplatform-verification");

        service = new TenantDomainManagementService(
                tenantJpaRepository, tenantDomainJpaRepository,
                domainVerificationPort, tenantCapabilityPort, props);

        tenant = new TenantJpaEntity();
        tenant.setId(tenantId);
        tenant.setCode("royal-palm");
        tenant.setStatus(TenantStatus.ACTIVE);
    }

    @Test
    void listDomains_returnsDomainsSortedByPrimaryFirst() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        TenantDomainJpaEntity sub = buildSubdomain(tenantId);
        TenantDomainJpaEntity custom = buildCustomDomain(tenantId, "app.royalpalm.mu");
        when(tenantDomainJpaRepository.findByTenant_IdOrderByPrimaryDescFqdnAsc(tenantId))
                .thenReturn(List.of(sub, custom));

        List<TenantDomainDto> result = service.listDomains(tenantId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).domainType()).isEqualTo(DomainType.SUBDOMAIN);
        assertThat(result.get(1).domainType()).isEqualTo(DomainType.CUSTOM_DOMAIN);
        assertThat(result.get(1).dnsInstructions()).isNotNull();
    }

    @Test
    void addCustomDomain_createsUnverifiedDomain() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(tenantCapabilityPort.supportsCustomDomain(tenantId)).thenReturn(true);
        when(tenantDomainJpaRepository.existsByFqdnIgnoreCase("app.royalpalm.mu")).thenReturn(false);
        when(tenantDomainJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TenantDomainDto result = service.addCustomDomain(tenantId, new AddCustomDomainRequest("app.royalpalm.mu"));

        assertThat(result.fqdn()).isEqualTo("app.royalpalm.mu");
        assertThat(result.domainType()).isEqualTo(DomainType.CUSTOM_DOMAIN);
        assertThat(result.verified()).isFalse();
        assertThat(result.primary()).isFalse();
        assertThat(result.sslStatus()).isEqualTo(SslStatus.PENDING);
        assertThat(result.verificationToken()).isNotBlank();
        assertThat(result.dnsInstructions()).isNotNull();
        assertThat(result.dnsInstructions().cnameTarget()).isEqualTo("cname.hotelplatform.local");
        assertThat(result.dnsInstructions().txtHost()).startsWith("_hotelplatform-verification.");
    }

    @Test
    void addCustomDomain_rejectsWhenCapabilityDenied() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(tenantCapabilityPort.supportsCustomDomain(tenantId)).thenReturn(false);

        assertThatThrownBy(() -> service.addCustomDomain(tenantId, new AddCustomDomainRequest("app.royalpalm.mu")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Business or Enterprise plan");
    }

    @Test
    void addCustomDomain_rejectsDuplicateFqdn() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(tenantCapabilityPort.supportsCustomDomain(tenantId)).thenReturn(true);
        when(tenantDomainJpaRepository.existsByFqdnIgnoreCase("app.royalpalm.mu")).thenReturn(true);

        assertThatThrownBy(() -> service.addCustomDomain(tenantId, new AddCustomDomainRequest("app.royalpalm.mu")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void verifyDomain_successTransitionsToVerifiedAndActive() {
        TenantDomainJpaEntity domain = buildCustomDomain(tenantId, "app.royalpalm.mu");
        UUID domainId = domain.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(domain));
        when(domainVerificationPort.verify(anyString(), anyString()))
                .thenReturn(DomainVerificationPort.DomainVerificationResult.success());
        when(tenantDomainJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TenantDomainDto result = service.verifyDomain(tenantId, domainId);

        assertThat(result.verified()).isTrue();
        assertThat(result.sslStatus()).isEqualTo(SslStatus.ACTIVE);
    }

    @Test
    void verifyDomain_failureThrowsException() {
        TenantDomainJpaEntity domain = buildCustomDomain(tenantId, "app.royalpalm.mu");
        UUID domainId = domain.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(domain));
        when(domainVerificationPort.verify(anyString(), anyString()))
                .thenReturn(DomainVerificationPort.DomainVerificationResult.failed("TXT record not found"));

        assertThatThrownBy(() -> service.verifyDomain(tenantId, domainId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TXT record not found");
    }

    @Test
    void setPrimaryDomain_rejectsUnverifiedDomain() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        TenantDomainJpaEntity domain = buildCustomDomain(tenantId, "app.royalpalm.mu");
        UUID domainId = domain.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(domain));

        assertThatThrownBy(() -> service.setPrimaryDomain(tenantId, domainId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unverified");
    }

    @Test
    void setPrimaryDomain_succeeds_whenVerified() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        TenantDomainJpaEntity domain = buildCustomDomain(tenantId, "app.royalpalm.mu");
        domain.setVerified(true);
        domain.setSslStatus(SslStatus.ACTIVE);
        UUID domainId = domain.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(domain));
        when(tenantDomainJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TenantDomainDto result = service.setPrimaryDomain(tenantId, domainId);

        assertThat(result.primary()).isTrue();
        verify(tenantDomainJpaRepository).clearPrimaryExcept(tenantId, domainId);
    }

    @Test
    void deleteDomain_rejectsSubdomainDeletion() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        TenantDomainJpaEntity sub = buildSubdomain(tenantId);
        UUID domainId = sub.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(sub));

        assertThatThrownBy(() -> service.deleteDomain(tenantId, domainId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("platform subdomain cannot be deleted");
    }

    @Test
    void deleteDomain_rejectsLastDomain() {
        when(tenantJpaRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        TenantDomainJpaEntity domain = buildCustomDomain(tenantId, "app.royalpalm.mu");
        UUID domainId = domain.getId();
        when(tenantDomainJpaRepository.findByIdAndTenant_Id(domainId, tenantId)).thenReturn(Optional.of(domain));
        when(tenantDomainJpaRepository.countByTenant_Id(tenantId)).thenReturn(1L);

        assertThatThrownBy(() -> service.deleteDomain(tenantId, domainId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("last active domain");
    }

    // --- helpers ---

    private TenantDomainJpaEntity buildSubdomain(UUID tenantId) {
        TenantDomainJpaEntity d = new TenantDomainJpaEntity();
        d.setId(UUID.randomUUID());
        TenantJpaEntity t = new TenantJpaEntity(); t.setId(tenantId);
        d.setTenant(t);
        d.setFqdn("royal-palm.hotelplatform.local");
        d.setDomainType(DomainType.SUBDOMAIN);
        d.setPrimary(true);
        d.setVerified(true);
        d.setSslStatus(SslStatus.ACTIVE);
        return d;
    }

    private TenantDomainJpaEntity buildCustomDomain(UUID tenantId, String fqdn) {
        TenantDomainJpaEntity d = new TenantDomainJpaEntity();
        d.setId(UUID.randomUUID());
        TenantJpaEntity t = new TenantJpaEntity(); t.setId(tenantId);
        d.setTenant(t);
        d.setFqdn(fqdn);
        d.setDomainType(DomainType.CUSTOM_DOMAIN);
        d.setPrimary(false);
        d.setVerified(false);
        d.setSslStatus(SslStatus.PENDING);
        d.setVerificationToken("tok-" + UUID.randomUUID());
        return d;
    }
}
