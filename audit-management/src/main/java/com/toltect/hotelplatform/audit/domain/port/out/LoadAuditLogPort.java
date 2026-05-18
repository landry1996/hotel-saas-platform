package com.toltect.hotelplatform.audit.domain.port.out;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;

import java.util.List;

public interface LoadAuditLogPort {
    List<AuditLogEntry> loadAll();
}
