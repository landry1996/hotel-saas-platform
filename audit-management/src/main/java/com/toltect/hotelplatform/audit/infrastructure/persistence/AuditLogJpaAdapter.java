package com.toltect.hotelplatform.audit.infrastructure.persistence;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.LoadAuditLogPort;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.audit.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditLogJpaAdapter implements SaveAuditLogPort, LoadAuditLogPort {
    private final AuditLogJpaRepository auditLogJpaRepository;

    public AuditLogJpaAdapter(AuditLogJpaRepository auditLogJpaRepository) {
        this.auditLogJpaRepository = auditLogJpaRepository;
    }

    @Override
    public AuditLogEntry save(AuditLogEntry entry) {
        return AuditPersistenceMapper.toDomain(auditLogJpaRepository.save(AuditPersistenceMapper.toEntity(entry)));
    }

    @Override
    public List<AuditLogEntry> loadAll() {
        return auditLogJpaRepository.findAll().stream().map(AuditPersistenceMapper::toDomain).toList();
    }
}
