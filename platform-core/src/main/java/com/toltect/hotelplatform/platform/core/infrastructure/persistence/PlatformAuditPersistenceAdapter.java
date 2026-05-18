package com.toltect.hotelplatform.platform.core.infrastructure.persistence;

import com.toltect.hotelplatform.platform.core.application.dto.PlatformAuditEventDto;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadPlatformAuditLogPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SavePlatformAuditLogPort;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformAuditLogJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformAuditLogJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Component
public class PlatformAuditPersistenceAdapter implements SavePlatformAuditLogPort, LoadPlatformAuditLogPort {

    private final PlatformAuditLogJpaRepository repository;

    public PlatformAuditPersistenceAdapter(PlatformAuditLogJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void log(UUID actorUserId, String actorEmail, String eventType,
                    UUID targetTenantId, UUID targetUserId,
                    String detailsJson, String ipAddress, String userAgent) {
        PlatformAuditLogJpaEntity e = new PlatformAuditLogJpaEntity();
        e.setId(UUID.randomUUID());
        e.setEventType(eventType);
        e.setActorUserId(actorUserId);
        e.setActorEmail(actorEmail);
        e.setTargetTenantId(targetTenantId);
        e.setTargetUserId(targetUserId);
        e.setDetailsJson(detailsJson);
        e.setIpAddress(ipAddress);
        e.setUserAgent(userAgent);
        e.setOccurredAt(OffsetDateTime.now(ZoneOffset.UTC));
        repository.save(e);
    }

    @Override
    public List<PlatformAuditEventDto> findAll(int limit) {
        return repository.findAllByOrderByOccurredAtDesc(PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<PlatformAuditEventDto> findSuspicious(Instant from, Instant to, int limit) {
        return repository.findSuspiciousBetween(
                from.atOffset(ZoneOffset.UTC),
                to.atOffset(ZoneOffset.UTC),
                PageRequest.of(0, limit)
        ).stream().map(this::toDto).toList();
    }

    @Override
    public long countBetween(Instant from, Instant to) {
        return repository.countByOccurredAtBetween(
                from.atOffset(ZoneOffset.UTC),
                to.atOffset(ZoneOffset.UTC));
    }

    @Override
    public long countSuspiciousBetween(Instant from, Instant to) {
        return repository.countSuspiciousEventsBetween(
                from.atOffset(ZoneOffset.UTC),
                to.atOffset(ZoneOffset.UTC));
    }

    @Override
    public List<PlatformAuditEventDto> findByActor(UUID actorUserId, int limit) {
        return repository.findByActorUserIdOrderByOccurredAtDesc(actorUserId, PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<PlatformAuditEventDto> findByTenant(UUID tenantId, int limit) {
        return repository.findByTargetTenantIdOrderByOccurredAtDesc(tenantId, PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<PlatformAuditEventDto> findByEventType(String eventType, int limit) {
        return repository.findByEventTypeOrderByOccurredAtDesc(eventType, PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<PlatformAuditEventDto> findBetween(Instant from, Instant to, int limit) {
        return repository.findBetween(
                from.atOffset(ZoneOffset.UTC),
                to.atOffset(ZoneOffset.UTC),
                PageRequest.of(0, limit)
        ).stream().map(this::toDto).toList();
    }

    private PlatformAuditEventDto toDto(PlatformAuditLogJpaEntity e) {
        return new PlatformAuditEventDto(
                e.getId(),
                e.getEventType(),
                e.getActorUserId(),
                e.getActorEmail(),
                e.getTargetTenantId(),
                e.getTargetUserId(),
                e.getDetailsJson(),
                e.getIpAddress(),
                e.getUserAgent(),
                e.getOccurredAt() != null ? e.getOccurredAt().toInstant() : null
        );
    }
}
