package com.toltect.hotelplatform.audit.domain.port.out;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;

public interface SaveAuditLogPort {
    AuditLogEntry save(AuditLogEntry entry);
}
