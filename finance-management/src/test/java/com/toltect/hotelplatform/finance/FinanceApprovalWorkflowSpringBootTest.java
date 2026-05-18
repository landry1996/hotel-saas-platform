package com.toltect.hotelplatform.finance;

import com.toltect.hotelplatform.finance.application.command.ApproveRequestCommand;
import com.toltect.hotelplatform.finance.application.command.CreateApprovalRequestCommand;
import com.toltect.hotelplatform.finance.application.service.ApprovalWorkflowApplicationService;
import com.toltect.hotelplatform.finance.domain.model.ApprovalRequest;
import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.finance.domain.port.out.SaveApprovalRequestPort;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceApprovalWorkflowSpringBootTest {

    @Test
    void shouldCreateAndApproveRequest() {
        Map<UUID, ApprovalRequest> store = new ConcurrentHashMap<>();
        SaveApprovalRequestPort savePort = new SaveApprovalRequestPort() {
            @Override
            public ApprovalRequest save(ApprovalRequest request) {
                store.put(request.id(), request);
                return request;
            }

            @Override
            public Optional<ApprovalRequest> findById(UUID id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public Optional<ApprovalRequest> findByIdForUpdate(UUID id) {
                return findById(id);
            }

            @Override
            public List<ApprovalRequest> findByTenantId(UUID tenantId) {
                return store.values().stream()
                        .filter(r -> r.tenantId().equals(tenantId))
                        .toList();
            }
        };

        ApprovalWorkflowApplicationService service = new ApprovalWorkflowApplicationService(
                savePort,
                actionType -> true,
                event -> {}
        );

        UUID tenantId = UUID.randomUUID();
        UUID requesterId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();

        var created = service.create(new CreateApprovalRequestCommand(
                tenantId,
                ApprovalActionType.PERIOD_CLOSING,
                "ACCOUNTING_PERIOD",
                UUID.randomUUID().toString(),
                "{}",
                requesterId
        ));

        var approved = service.approve(new ApproveRequestCommand(
                created.id(),
                approverId,
                "Looks good"
        ));

        assertEquals(ApprovalRequestStatus.APPROVED, approved.status());
    }
}
