package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.CreateSupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.application.dto.SupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessScope;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SavePlatformAuditLogPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SaveSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.toltect.hotelplatform.platform.core.domain.event.SupportAccessRequestedEvent;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportAccessServiceTest {

    @Mock SaveSupportAccessRequestPort savePort;
    @Mock LoadSupportAccessRequestPort loadPort;
    @Mock SavePlatformAuditLogPort auditPort;
    @Mock TenantJpaRepository tenantRepository;
    @Mock PlatformUserJpaRepository userRepository;
    @Mock ApplicationEventPublisher eventPublisher;

    SupportAccessService service;

    UUID requesterId = UUID.randomUUID();
    UUID tenantId   = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new SupportAccessService(savePort, loadPort, auditPort,
                tenantRepository, userRepository, eventPublisher);
    }

    @Test
    void requestAccess_persistsAndPublishesEvent() {
        TenantJpaEntity tenant = tenantEntity(tenantId, "royal-palm");
        PlatformUserJpaEntity user = userEntity(requesterId, "support@hotel.com");
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(userRepository.findById(requesterId)).thenReturn(Optional.of(user));
        when(savePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateSupportAccessRequestDto dto = new CreateSupportAccessRequestDto(
                tenantId, SupportAccessScope.TECHNICAL_DIAGNOSTIC,
                "We need to diagnose a booking sync issue affecting the tenant."
        );
        SupportAccessRequestDto result = service.requestAccess(requesterId, dto, "127.0.0.1", "JUnit/5");

        assertThat(result.status()).isEqualTo(SupportAccessStatus.REQUESTED);
        assertThat(result.scope()).isEqualTo(SupportAccessScope.TECHNICAL_DIAGNOSTIC);
        assertThat(result.readOnly()).isTrue();
        verify(auditPort).log(eq(requesterId), eq("support@hotel.com"),
                eq("SUPPORT_ACCESS_REQUESTED"), eq(tenantId), isNull(), anyString(),
                eq("127.0.0.1"), eq("JUnit/5"));
        verify(eventPublisher, atLeastOnce()).publishEvent(isA(SupportAccessRequestedEvent.class));
    }

    @Test
    void requestAccess_throwsWhenTenantNotFound() {
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.empty());

        CreateSupportAccessRequestDto dto = new CreateSupportAccessRequestDto(
                tenantId, SupportAccessScope.BOOKING_SUPPORT_READONLY,
                "Need to investigate booking discrepancy reported by tenant owner."
        );
        assertThatThrownBy(() -> service.requestAccess(requesterId, dto, null, null))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void approveRequest_transitionsToApproved() {
        UUID requestId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();
        SupportAccessRequest pending = pendingRequest(requestId, requesterId, tenantId);

        TenantJpaEntity tenant = tenantEntity(tenantId, "royal-palm");
        PlatformUserJpaEntity approver = userEntity(approverId, "admin@hotel.com");
        when(loadPort.findById(requestId)).thenReturn(Optional.of(pending));
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(userRepository.findById(approverId)).thenReturn(Optional.of(approver));
        when(savePort.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findById(requesterId)).thenReturn(Optional.of(userEntity(requesterId, "support@hotel.com")));

        SupportAccessRequestDto result = service.approveRequest(requestId, approverId, "Approved for 8h diagnostic");

        assertThat(result.status()).isEqualTo(SupportAccessStatus.APPROVED);
        assertThat(result.expiresAt()).isAfter(Instant.now());
        verify(auditPort).log(eq(approverId), eq("admin@hotel.com"),
                eq("SUPPORT_ACCESS_APPROVED"), eq(tenantId), eq(requesterId), anyString(), isNull(), isNull());
    }

    @Test
    void approveRequest_throwsWhenNotRequested() {
        UUID requestId = UUID.randomUUID();
        SupportAccessRequest alreadyApproved = new SupportAccessRequest(
                requestId, requesterId, tenantId,
                SupportAccessScope.TECHNICAL_DIAGNOSTIC, "justification",
                SupportAccessStatus.APPROVED, true, false,
                UUID.randomUUID(), null, Instant.now().plusSeconds(3600),
                null, null, null, Instant.now(), Instant.now()
        );
        when(loadPort.findById(requestId)).thenReturn(Optional.of(alreadyApproved));

        assertThatThrownBy(() -> service.approveRequest(requestId, UUID.randomUUID(), "note"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void revokeAccess_transitionsToRevoked() {
        UUID requestId = UUID.randomUUID();
        UUID revokerId = UUID.randomUUID();
        SupportAccessRequest approved = new SupportAccessRequest(
                requestId, requesterId, tenantId,
                SupportAccessScope.TECHNICAL_DIAGNOSTIC, "justification",
                SupportAccessStatus.APPROVED, true, false,
                revokerId, null, Instant.now().plusSeconds(3600),
                null, null, null, Instant.now(), Instant.now()
        );
        TenantJpaEntity tenant = tenantEntity(tenantId, "royal-palm");
        PlatformUserJpaEntity revoker = userEntity(revokerId, "admin@hotel.com");

        when(loadPort.findById(requestId)).thenReturn(Optional.of(approved));
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(userRepository.findById(revokerId)).thenReturn(Optional.of(revoker));
        when(savePort.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findById(requesterId)).thenReturn(Optional.of(userEntity(requesterId, "support@hotel.com")));

        SupportAccessRequestDto result = service.revokeAccess(requestId, revokerId, "Issue resolved");

        assertThat(result.status()).isEqualTo(SupportAccessStatus.REVOKED);
    }

    @Test
    void listPending_returnsPendingRequests() {
        SupportAccessRequest r = pendingRequest(UUID.randomUUID(), requesterId, tenantId);
        when(loadPort.findByStatus(SupportAccessStatus.REQUESTED)).thenReturn(List.of(r));
        TenantJpaEntity tenant = tenantEntity(tenantId, "royal-palm");
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));

        List<SupportAccessRequestDto> result = service.listPending();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(SupportAccessStatus.REQUESTED);
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private SupportAccessRequest pendingRequest(UUID id, UUID requester, UUID tenant) {
        return new SupportAccessRequest(
                id, requester, tenant,
                SupportAccessScope.TECHNICAL_DIAGNOSTIC,
                "Need to investigate a production issue in the booking module.",
                SupportAccessStatus.REQUESTED,
                true, false, null, null, null, null, null, null,
                Instant.now(), Instant.now()
        );
    }

    private TenantJpaEntity tenantEntity(UUID id, String code) {
        TenantJpaEntity t = new TenantJpaEntity();
        t.setId(id);
        t.setCode(code);
        return t;
    }

    private PlatformUserJpaEntity userEntity(UUID id, String email) {
        PlatformUserJpaEntity u = new PlatformUserJpaEntity();
        u.setId(id);
        u.setEmail(email);
        return u;
    }
}
