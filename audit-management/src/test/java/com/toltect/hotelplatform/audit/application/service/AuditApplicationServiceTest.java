package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.LoadAuditLogPort;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuditApplicationServiceTest {
    @Test
    void shouldCreateAuditLog() {
        SaveAuditLogPort savePort = entry -> entry;
        LoadAuditLogPort loadPort = List::of;
        AuditApplicationService service = new AuditApplicationService(savePort, loadPort);
        var dto = service.create(new AuditLogEntry(UUID.randomUUID(), OffsetDateTime.now(), "SYSTEM", "user@test.com", "CREATE", "Reservation", UUID.randomUUID().toString(), null, "after", "TENANT-A", "REQ-1", "127.0.0.1", "SUCCESS", OffsetDateTime.now()));
        assertThat(dto.actorIdentifier()).isEqualTo("user@test.com");
        assertThat(dto.tenantCode()).isEqualTo("TENANT-A");
    }
}
