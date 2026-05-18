package com.toltect.hotelplatform.finance.application.service;

import com.toltect.hotelplatform.finance.application.command.ExecutePeriodClosingCommand;
import com.toltect.hotelplatform.finance.domain.model.*;
import com.toltect.hotelplatform.finance.domain.port.out.*;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import com.toltect.hotelplatform.shared.kernel.exception.ConflictException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountingPeriodClosingServiceTest {

    @Test
    void executeShouldFailWhenApprovalNotApproved() {
        UUID tenantId = UUID.randomUUID();
        UUID periodId = UUID.randomUUID();
        UUID requestedBy = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        UUID approvalId = UUID.randomUUID();
        SaveAccountingPeriodCloseJobPort savePort = job -> job;
        LoadAccountingPeriodCloseJobPort loadPort = new LoadAccountingPeriodCloseJobPort() {
            @Override public Optional<AccountingPeriodCloseJob> loadById(UUID id) { return Optional.of(new AccountingPeriodCloseJob(jobId, periodId, AccountingPeriodCloseStatus.STARTED, Instant.now(), null, requestedBy.toString(), null, null)); }
            @Override public Optional<AccountingPeriodCloseJob> loadByIdForUpdate(UUID id) { return loadById(id); }
        };
        SaveAccountingPeriodCloseApprovalBridgePort saveBridge = bridge -> bridge;
        LoadAccountingPeriodCloseApprovalBridgePort loadBridge = closeJobId -> Optional.of(new AccountingPeriodCloseApprovalBridge(UUID.randomUUID(), jobId, approvalId, Instant.now(), null));
        ApprovalWorkflowApplicationService approvalService = new ApprovalWorkflowApplicationService(new SaveApprovalRequestPort() {
            @Override public ApprovalRequest save(ApprovalRequest request) { return request; }
            @Override public Optional<ApprovalRequest> findById(UUID id) { return Optional.empty(); }
            @Override public Optional<ApprovalRequest> findByIdForUpdate(UUID id) { return Optional.empty(); }
            @Override public List<ApprovalRequest> findByTenantId(UUID t) { return List.of(new ApprovalRequest(approvalId, tenantId, ApprovalActionType.PERIOD_CLOSING, "ACCOUNTING_PERIOD_CLOSE_JOB", jobId.toString(), "{}", requestedBy, null, ApprovalRequestStatus.PENDING, Instant.now(), null, null)); }
        }, actionType -> true, event -> {});
        AccountingPeriodClosingService service = new AccountingPeriodClosingService(savePort, loadPort, List.of((ClosingStepStrategy) job -> job), approvalService, saveBridge, loadBridge, event -> {});
        assertThrows(ConflictException.class, () -> service.execute(new ExecutePeriodClosingCommand(tenantId, jobId)));
    }
}
