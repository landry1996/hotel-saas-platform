package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.PlatformAuditEventDto;
import com.toltect.hotelplatform.platform.core.application.dto.SecurityOverviewDto;
import com.toltect.hotelplatform.platform.core.application.dto.SuspiciousActivityDto;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadPlatformAuditLogPort;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.SupportAccessRequestJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PlatformAdminAuditService {

    private static final int DEFAULT_LIMIT = 200;

    private final LoadPlatformAuditLogPort loadPort;
    private final SupportAccessRequestJpaRepository supportAccessRepository;
    private final TenantJpaRepository tenantRepository;

    public PlatformAdminAuditService(LoadPlatformAuditLogPort loadPort,
                                     SupportAccessRequestJpaRepository supportAccessRepository,
                                     TenantJpaRepository tenantRepository) {
        this.loadPort = loadPort;
        this.supportAccessRepository = supportAccessRepository;
        this.tenantRepository = tenantRepository;
    }

    public List<PlatformAuditEventDto> getByActor(UUID actorUserId) {
        return loadPort.findByActor(actorUserId, DEFAULT_LIMIT);
    }

    public List<PlatformAuditEventDto> getByTenant(UUID tenantId) {
        return loadPort.findByTenant(tenantId, DEFAULT_LIMIT);
    }

    public List<PlatformAuditEventDto> getByEventType(String eventType) {
        return loadPort.findByEventType(eventType, DEFAULT_LIMIT);
    }

    public List<PlatformAuditEventDto> getRange(Instant from, Instant to) {
        return loadPort.findBetween(from, to, DEFAULT_LIMIT);
    }

    public SecurityOverviewDto getSecurityOverview() {
        Instant now = Instant.now();
        Instant startOfDay = now.truncatedTo(ChronoUnit.DAYS);

        long auditEventsToday = loadPort.countBetween(startOfDay, now);
        long deniedEventsToday = loadPort.countSuspiciousBetween(startOfDay, now);
        long activeSupportAccesses = supportAccessRepository.countActiveNonExpired();
        long pendingSupportRequests = supportAccessRepository.countByStatus(SupportAccessStatus.REQUESTED);
        long suspendedTenants = tenantRepository.countByStatus(TenantStatus.SUSPENDED);

        return new SecurityOverviewDto(auditEventsToday, deniedEventsToday, activeSupportAccesses,
                pendingSupportRequests, suspendedTenants, now);
    }

    public List<PlatformAuditEventDto> listAllAuditEvents() {
        return loadPort.findAll(DEFAULT_LIMIT);
    }

    public List<SuspiciousActivityDto> getSuspiciousActivities() {
        Instant to = Instant.now();
        Instant from = to.minus(7, ChronoUnit.DAYS);
        return loadPort.findSuspicious(from, to, DEFAULT_LIMIT)
                .stream()
                .map(e -> new SuspiciousActivityDto(
                        e.id(),
                        e.eventType(),
                        "Suspicious event detected: " + e.eventType(),
                        e.actorEmail(),
                        e.targetTenantId(),
                        e.ipAddress(),
                        e.occurredAt(),
                        classifySeverity(e.eventType())
                ))
                .toList();
    }

    private String classifySeverity(String eventType) {
        if (eventType == null) return "LOW";
        String upper = eventType.toUpperCase();
        if (upper.contains("UNAUTHORIZED")) return "CRITICAL";
        if (upper.contains("DENIED")) return "HIGH";
        if (upper.contains("REJECTED")) return "MEDIUM";
        return "LOW";
    }
}
