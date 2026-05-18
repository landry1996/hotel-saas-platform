package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.TenantAdminSummaryDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantBillingAdminDto;
import com.toltect.hotelplatform.platform.core.domain.model.SaasPlan;
import com.toltect.hotelplatform.platform.core.domain.model.SubscriptionStatus;
import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantSubscriptionJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantMembershipJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantSubscriptionJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlatformAdminTenantServiceTest {

    @Mock TenantJpaRepository tenantRepository;
    @Mock TenantMembershipJpaRepository membershipRepository;
    @Mock TenantSubscriptionJpaRepository subscriptionRepository;

    PlatformAdminTenantService service;

    @BeforeEach
    void setUp() {
        service = new PlatformAdminTenantService(tenantRepository, membershipRepository, subscriptionRepository);
    }

    @Test
    void listAllTenants_returnsSummaryForEachTenant() {
        UUID tenantId = UUID.randomUUID();
        TenantJpaEntity tenant = tenantEntity(tenantId, "royal-palm", "Royal Palm");
        when(tenantRepository.findAll()).thenReturn(List.of(tenant));
        when(membershipRepository.findByTenant_Id(tenantId)).thenReturn(List.of());
        when(subscriptionRepository.findByTenantId(tenantId)).thenReturn(Optional.empty());

        List<TenantAdminSummaryDto> result = service.listAllTenants();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).code()).isEqualTo("royal-palm");
        assertThat(result.get(0).memberCount()).isZero();
        assertThat(result.get(0).plan()).isEqualTo("NONE");
    }

    @Test
    void listAllTenants_includesMemberCountAndPlan() {
        UUID tenantId = UUID.randomUUID();
        TenantJpaEntity tenant = tenantEntity(tenantId, "sunset", "Sunset");
        TenantSubscriptionJpaEntity sub = subscriptionEntity(tenantId, SaasPlan.BUSINESS, SubscriptionStatus.ACTIVE);

        when(tenantRepository.findAll()).thenReturn(List.of(tenant));
        when(membershipRepository.findByTenant_Id(tenantId)).thenReturn(List.of(mock(
                com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity.class),
                mock(com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity.class)));
        when(subscriptionRepository.findByTenantId(tenantId)).thenReturn(Optional.of(sub));

        List<TenantAdminSummaryDto> result = service.listAllTenants();

        assertThat(result.get(0).memberCount()).isEqualTo(2);
        assertThat(result.get(0).plan()).isEqualTo("BUSINESS");
    }

    @Test
    void getTenantById_throwsWhenNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(tenantRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTenantById(unknownId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listBillingOverview_returnsNoSubscriptionWhenMissing() {
        UUID tenantId = UUID.randomUUID();
        TenantJpaEntity tenant = tenantEntity(tenantId, "test-hotel", "Test Hotel");
        when(tenantRepository.findAll()).thenReturn(List.of(tenant));
        when(subscriptionRepository.findByTenantId(tenantId)).thenReturn(Optional.empty());

        List<TenantBillingAdminDto> result = service.listBillingOverview();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).subscriptionStatus()).isEqualTo("NO_SUBSCRIPTION");
        assertThat(result.get(0).trialActive()).isFalse();
    }

    @Test
    void listBillingOverview_detectsActiveTrial() {
        UUID tenantId = UUID.randomUUID();
        TenantJpaEntity tenant = tenantEntity(tenantId, "trial-hotel", "Trial Hotel");
        TenantSubscriptionJpaEntity sub = subscriptionEntity(tenantId, SaasPlan.STARTER, SubscriptionStatus.TRIAL);
        sub.setTrialEndsAt(OffsetDateTime.now().plusDays(7));

        when(tenantRepository.findAll()).thenReturn(List.of(tenant));
        when(subscriptionRepository.findByTenantId(tenantId)).thenReturn(Optional.of(sub));

        List<TenantBillingAdminDto> result = service.listBillingOverview();

        assertThat(result.get(0).trialActive()).isTrue();
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private TenantJpaEntity tenantEntity(UUID id, String code, String publicName) {
        TenantJpaEntity t = new TenantJpaEntity();
        t.setId(id);
        t.setCode(code);
        t.setPublicName(publicName);
        t.setLegalName(publicName + " Ltd");
        t.setSchemaName("htl_" + code.replace("-", "_"));
        t.setStatus(TenantStatus.ACTIVE);
        t.setTimezone("Indian/Mauritius");
        t.setLocale("en-MU");
        t.setCurrencyCode("MUR");
        return t;
    }

    private TenantSubscriptionJpaEntity subscriptionEntity(UUID tenantId, SaasPlan plan, SubscriptionStatus status) {
        TenantSubscriptionJpaEntity s = new TenantSubscriptionJpaEntity();
        s.setId(UUID.randomUUID());
        s.setTenantId(tenantId);
        s.setPlanCode(plan);
        s.setStatus(status);
        s.setCurrentPeriodStart(OffsetDateTime.now().minusMonths(1));
        s.setCurrentPeriodEnd(OffsetDateTime.now().plusMonths(1));
        return s;
    }
}
