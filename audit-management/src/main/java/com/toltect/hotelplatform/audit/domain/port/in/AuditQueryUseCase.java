package com.toltect.hotelplatform.audit.domain.port.in;

import com.toltect.hotelplatform.audit.application.dto.AuditLogDto;

import java.util.List;

public interface AuditQueryUseCase {
    List<AuditLogDto> listAuditLogs();
}
