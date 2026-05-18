package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.finance.domain.event.ApprovalApprovedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRejectedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ApprovalDecisionAuditListener {
    private final SaveAuditLogPort saveAuditLogPort;

    @EventListener
    public void onRequested(ApprovalRequestedEvent event) {
        save("APPROVAL_REQUESTED", event.id().toString(), event.requestedBy().toString(), event.occurredAt().atOffset(ZoneOffset.UTC));
    }

    @EventListener
    public void onApproved(ApprovalApprovedEvent event) {
        save("APPROVAL_APPROVED", event.approvalRequestId().toString(), event.approvedBy().toString(), event.occurredAt().atOffset(ZoneOffset.UTC));
    }

    @EventListener
    public void onRejected(ApprovalRejectedEvent event) {
        save("APPROVAL_REJECTED", event.approvalRequestId().toString(), event.rejectedBy().toString(), event.occurredAt().atOffset(ZoneOffset.UTC));
    }

    private void save(String action, String targetId, String actor, OffsetDateTime actionAt) {
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), actionAt, "USER", actor, action,
                "APPROVAL_REQUEST", targetId, null, null,
                null, null, null, "SUCCESS", OffsetDateTime.now()));
    }
}
