package com.toltect.hotelplatform.platform.core.domain.port.out;

import com.toltect.hotelplatform.platform.core.application.dto.PlatformAuditEventDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LoadPlatformAuditLogPort {

    List<PlatformAuditEventDto> findAll(int limit);

    List<PlatformAuditEventDto> findByActor(UUID actorUserId, int limit);

    List<PlatformAuditEventDto> findByTenant(UUID tenantId, int limit);

    List<PlatformAuditEventDto> findByEventType(String eventType, int limit);

    List<PlatformAuditEventDto> findBetween(Instant from, Instant to, int limit);

    List<PlatformAuditEventDto> findSuspicious(Instant from, Instant to, int limit);

    long countBetween(Instant from, Instant to);

    long countSuspiciousBetween(Instant from, Instant to);
}
