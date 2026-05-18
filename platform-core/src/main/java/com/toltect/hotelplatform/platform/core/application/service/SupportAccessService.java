package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.CreateSupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.application.dto.SupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.domain.event.SupportAccessRequestedEvent;
import com.toltect.hotelplatform.platform.core.domain.event.SupportAccessStatusChangedEvent;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.domain.port.in.SupportAccessUseCase;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SavePlatformAuditLogPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SaveSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import com.toltect.hotelplatform.shared.kernel.exception.UnauthorizedException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SupportAccessService implements SupportAccessUseCase {

    private static final int DEFAULT_ACCESS_HOURS = 8;

    private final SaveSupportAccessRequestPort savePort;
    private final LoadSupportAccessRequestPort loadPort;
    private final SavePlatformAuditLogPort auditPort;
    private final TenantJpaRepository tenantRepository;
    private final PlatformUserJpaRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public SupportAccessService(SaveSupportAccessRequestPort savePort,
                                LoadSupportAccessRequestPort loadPort,
                                SavePlatformAuditLogPort auditPort,
                                TenantJpaRepository tenantRepository,
                                PlatformUserJpaRepository userRepository,
                                ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.auditPort = auditPort;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public SupportAccessRequestDto requestAccess(UUID requesterUserId, CreateSupportAccessRequestDto dto,
                                                 String ipAddress, String userAgent) {
        TenantJpaEntity tenant = tenantRepository.findById(dto.tenantId())
                .orElseThrow(() -> new NotFoundException("Tenant not found"));
        String requesterEmail = userRepository.findById(requesterUserId)
                .map(u -> u.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found"));

        SupportAccessRequest request = new SupportAccessRequest(
                UUID.randomUUID(),
                requesterUserId,
                dto.tenantId(),
                dto.scope(),
                dto.justification(),
                SupportAccessStatus.REQUESTED,
                dto.scope().isReadOnly(),
                dto.scope().isSensitiveDataAllowed(),
                null, null, null, null, null, null,
                Instant.now(), Instant.now()
        );
        SupportAccessRequest saved = savePort.save(request);

        auditPort.log(requesterUserId, requesterEmail, "SUPPORT_ACCESS_REQUESTED",
                dto.tenantId(), null,
                "{\"scope\":\"" + dto.scope() + "\"}",
                ipAddress, userAgent);

        eventPublisher.publishEvent(new SupportAccessRequestedEvent(
                saved.id(), requesterUserId, requesterEmail,
                tenant.getId(), tenant.getCode(),
                dto.scope(), dto.justification(), Instant.now()
        ));

        return toDto(saved, tenant.getCode());
    }

    @Override
    public SupportAccessRequestDto approveRequest(UUID requestId, UUID approverUserId, String reviewerNote) {
        SupportAccessRequest existing = loadPort.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Support access request not found"));
        if (existing.status() != SupportAccessStatus.REQUESTED) {
            throw new IllegalStateException("Request is not in REQUESTED state");
        }
        String approverEmail = userRepository.findById(approverUserId)
                .map(u -> u.getEmail())
                .orElse("unknown");
        TenantJpaEntity tenant = tenantRepository.findById(existing.tenantId()).orElseThrow();

        Instant expiresAt = Instant.now().plus(DEFAULT_ACCESS_HOURS, ChronoUnit.HOURS);
        SupportAccessRequest approved = new SupportAccessRequest(
                existing.id(), existing.requesterUserId(), existing.tenantId(),
                existing.scope(), existing.justification(),
                SupportAccessStatus.APPROVED,
                existing.readOnly(), existing.sensitiveDataAllowed(),
                approverUserId, null,
                expiresAt, null, null, reviewerNote,
                existing.createdAt(), Instant.now()
        );
        SupportAccessRequest saved = savePort.save(approved);

        auditPort.log(approverUserId, approverEmail, "SUPPORT_ACCESS_APPROVED",
                existing.tenantId(), existing.requesterUserId(),
                "{\"requestId\":\"" + requestId + "\",\"expiresAt\":\"" + expiresAt + "\"}",
                null, null);

        publishStatusChanged(saved, approverUserId, approverEmail, tenant.getCode());
        return toDto(saved, tenant.getCode());
    }

    @Override
    public SupportAccessRequestDto rejectRequest(UUID requestId, UUID rejectorUserId, String reviewerNote) {
        SupportAccessRequest existing = loadPort.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Support access request not found"));
        if (existing.status() != SupportAccessStatus.REQUESTED) {
            throw new IllegalStateException("Request is not in REQUESTED state");
        }
        String rejectorEmail = userRepository.findById(rejectorUserId)
                .map(u -> u.getEmail())
                .orElse("unknown");
        TenantJpaEntity tenant = tenantRepository.findById(existing.tenantId()).orElseThrow();

        SupportAccessRequest rejected = new SupportAccessRequest(
                existing.id(), existing.requesterUserId(), existing.tenantId(),
                existing.scope(), existing.justification(),
                SupportAccessStatus.REJECTED,
                existing.readOnly(), existing.sensitiveDataAllowed(),
                null, rejectorUserId,
                null, null, null, reviewerNote,
                existing.createdAt(), Instant.now()
        );
        SupportAccessRequest saved = savePort.save(rejected);

        auditPort.log(rejectorUserId, rejectorEmail, "SUPPORT_ACCESS_REJECTED",
                existing.tenantId(), existing.requesterUserId(),
                "{\"requestId\":\"" + requestId + "\"}",
                null, null);

        publishStatusChanged(saved, rejectorUserId, rejectorEmail, tenant.getCode());
        return toDto(saved, tenant.getCode());
    }

    @Override
    public SupportAccessRequestDto revokeAccess(UUID requestId, UUID revokerUserId, String reason) {
        SupportAccessRequest existing = loadPort.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Support access request not found"));
        if (existing.status() != SupportAccessStatus.APPROVED) {
            throw new IllegalStateException("Only approved access can be revoked");
        }
        String revokerEmail = userRepository.findById(revokerUserId)
                .map(u -> u.getEmail())
                .orElse("unknown");
        TenantJpaEntity tenant = tenantRepository.findById(existing.tenantId()).orElseThrow();

        SupportAccessRequest revoked = new SupportAccessRequest(
                existing.id(), existing.requesterUserId(), existing.tenantId(),
                existing.scope(), existing.justification(),
                SupportAccessStatus.REVOKED,
                existing.readOnly(), existing.sensitiveDataAllowed(),
                existing.approvedByUserId(), null,
                existing.expiresAt(), Instant.now(), revokerUserId, reason,
                existing.createdAt(), Instant.now()
        );
        SupportAccessRequest saved = savePort.save(revoked);

        auditPort.log(revokerUserId, revokerEmail, "SUPPORT_ACCESS_REVOKED",
                existing.tenantId(), existing.requesterUserId(),
                "{\"requestId\":\"" + requestId + "\",\"reason\":\"" + reason + "\"}",
                null, null);

        publishStatusChanged(saved, revokerUserId, revokerEmail, tenant.getCode());
        return toDto(saved, tenant.getCode());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportAccessRequestDto> listByRequester(UUID requesterUserId) {
        return loadPort.findByRequesterUserId(requesterUserId).stream()
                .map(r -> toDto(r, resolveTenantCode(r.tenantId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportAccessRequestDto> listByTenant(UUID tenantId) {
        return loadPort.findByTenantId(tenantId).stream()
                .map(r -> toDto(r, resolveTenantCode(r.tenantId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportAccessRequestDto> listPending() {
        return loadPort.findByStatus(SupportAccessStatus.REQUESTED).stream()
                .map(r -> toDto(r, resolveTenantCode(r.tenantId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SupportAccessRequestDto findActiveAccess(UUID requesterUserId, UUID tenantId) {
        return loadPort.findActiveByRequesterAndTenant(requesterUserId, tenantId)
                .map(r -> toDto(r, resolveTenantCode(r.tenantId())))
                .orElseThrow(() -> new NotFoundException("No active support access"));
    }

    private void publishStatusChanged(SupportAccessRequest r, UUID actorUserId, String actorEmail, String tenantCode) {
        String requesterEmail = userRepository.findById(r.requesterUserId())
                .map(u -> u.getEmail())
                .orElse("unknown");
        eventPublisher.publishEvent(new SupportAccessStatusChangedEvent(
                r.id(), r.requesterUserId(), requesterEmail,
                r.tenantId(), tenantCode,
                r.status(), r.reviewerNote(), actorUserId, Instant.now()
        ));
    }

    private String resolveTenantCode(UUID tenantId) {
        return tenantRepository.findById(tenantId).map(TenantJpaEntity::getCode).orElse("unknown");
    }

    private SupportAccessRequestDto toDto(SupportAccessRequest r, String tenantCode) {
        return new SupportAccessRequestDto(
                r.id(), r.requesterUserId(), r.tenantId(), tenantCode,
                r.scope(), r.justification(), r.status(),
                r.readOnly(), r.sensitiveDataAllowed(),
                r.reviewerNote(), r.expiresAt(),
                r.createdAt(), r.updatedAt()
        );
    }
}
