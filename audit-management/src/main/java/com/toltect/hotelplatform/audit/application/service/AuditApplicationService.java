package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.audit.application.dto.AuditLogDto;
import com.toltect.hotelplatform.audit.application.mapper.AuditMapper;
import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.in.AuditQueryUseCase;
import com.toltect.hotelplatform.audit.domain.port.out.LoadAuditLogPort;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class AuditApplicationService implements AuditQueryUseCase {
    private final SaveAuditLogPort saveAuditLogPort;
    private final LoadAuditLogPort loadAuditLogPort;

    public AuditLogDto create(AuditLogEntry entry) {
        return AuditMapper.toDto(saveAuditLogPort.save(entry));
    }

    public void log(String action, String resourceType, String resourceId, String details) {
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now, "SYSTEM", null, action,
                resourceType, resourceId, null, details,
                null, null, null, "SUCCESS", now));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogDto> listAuditLogs() {
        return loadAuditLogPort.loadAll().stream().map(AuditMapper::toDto).toList();
    }
}
