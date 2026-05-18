package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.toltect.hotelplatform.platform.core.application.dto.PlatformAuditEventDto;
import com.toltect.hotelplatform.platform.core.application.dto.SecurityOverviewDto;
import com.toltect.hotelplatform.platform.core.application.dto.SuspiciousActivityDto;
import com.toltect.hotelplatform.platform.core.application.service.PlatformAdminAuditService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/admin/security")
@PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SECURITY_AUDITOR')")
public class PlatformSecurityAdminController {

    private final PlatformAdminAuditService auditService;
    private final ObjectMapper objectMapper;

    public PlatformSecurityAdminController(PlatformAdminAuditService auditService, ObjectMapper objectMapper) {
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/overview")
    public ResponseEntity<SecurityOverviewDto> getOverview() {
        return ResponseEntity.ok(auditService.getSecurityOverview());
    }

    @GetMapping("/audit-events")
    public ResponseEntity<List<PlatformAuditEventDto>> getAuditEvents() {
        return ResponseEntity.ok(auditService.listAllAuditEvents());
    }

    @GetMapping("/suspicious-activity")
    public ResponseEntity<List<SuspiciousActivityDto>> getSuspiciousActivity() {
        return ResponseEntity.ok(auditService.getSuspiciousActivities());
    }

    @GetMapping("/compliance-export")
    public ResponseEntity<byte[]> exportCompliance(@RequestParam(defaultValue = "json") String format) {
        List<PlatformAuditEventDto> events = auditService.listAllAuditEvents();
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
        try {
            if ("csv".equalsIgnoreCase(format)) {
                byte[] csv = buildCsv(events);
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"compliance_export_" + timestamp + ".csv\"")
                        .contentType(MediaType.parseMediaType("text/csv"))
                        .body(csv);
            } else {
                byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(events);
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"compliance_export_" + timestamp + ".json\"")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(json);
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/audit-log/by-actor/{actorUserId}")
    public ResponseEntity<List<PlatformAuditEventDto>> byActor(@PathVariable UUID actorUserId) {
        return ResponseEntity.ok(auditService.getByActor(actorUserId));
    }

    @GetMapping("/audit-log/by-tenant/{tenantId}")
    public ResponseEntity<List<PlatformAuditEventDto>> byTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(auditService.getByTenant(tenantId));
    }

    @GetMapping("/audit-log/by-event")
    public ResponseEntity<List<PlatformAuditEventDto>> byEventType(@RequestParam String eventType) {
        return ResponseEntity.ok(auditService.getByEventType(eventType));
    }

    @GetMapping("/audit-log/range")
    public ResponseEntity<List<PlatformAuditEventDto>> range(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ResponseEntity.ok(auditService.getRange(from, to));
    }

    private byte[] buildCsv(List<PlatformAuditEventDto> events) {
        StringBuilder sb = new StringBuilder();
        sb.append("id,eventType,actorEmail,actorUserId,targetTenantId,ipAddress,userAgent,occurredAt\n");
        for (PlatformAuditEventDto e : events) {
            sb.append(csvField(e.id() != null ? e.id().toString() : "")).append(',');
            sb.append(csvField(e.eventType())).append(',');
            sb.append(csvField(e.actorEmail())).append(',');
            sb.append(csvField(e.actorUserId() != null ? e.actorUserId().toString() : "")).append(',');
            sb.append(csvField(e.targetTenantId() != null ? e.targetTenantId().toString() : "")).append(',');
            sb.append(csvField(e.ipAddress())).append(',');
            sb.append(csvField(e.userAgent())).append(',');
            sb.append(csvField(e.occurredAt() != null ? e.occurredAt().toString() : "")).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String csvField(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
