package com.toltect.hotelplatform.audit.infrastructure.web;

import com.toltect.hotelplatform.audit.application.dto.AuditLogDto;
import com.toltect.hotelplatform.audit.domain.port.in.AuditQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {
    private final AuditQueryUseCase auditQueryUseCase;

    @GetMapping("/logs")
    public List<AuditLogDto> listAuditLogs() {
        return auditQueryUseCase.listAuditLogs();
    }
}
