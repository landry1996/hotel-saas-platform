package com.toltect.hotelplatform.audit.domain.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;

public interface CriticalActionAuditStrategy {
    boolean supports(Object event);
    AuditLogEntry toAuditEntry(Object event);
}
