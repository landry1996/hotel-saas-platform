package com.toltect.hotelplatform.finance.application.service;

import com.toltect.hotelplatform.finance.application.command.ExecutePeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.command.StartPeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.dto.PeriodClosingDto;
import com.toltect.hotelplatform.finance.domain.event.PeriodClosingExecutedEvent;
import com.toltect.hotelplatform.finance.domain.event.PeriodClosingStartedEvent;
import com.toltect.hotelplatform.finance.domain.model.*;
import com.toltect.hotelplatform.finance.domain.port.in.AccountingPeriodClosingUseCase;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodCloseApprovalBridgePort;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodCloseJobPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodCloseApprovalBridgePort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodCloseJobPort;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.exception.ConflictException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AccountingPeriodClosingService implements AccountingPeriodClosingUseCase {
    private final SaveAccountingPeriodCloseJobPort savePort;
    private final LoadAccountingPeriodCloseJobPort loadPort;
    private final List<ClosingStepStrategy> strategies;
    private final ApprovalWorkflowApplicationService approvalWorkflowApplicationService;
    private final SaveAccountingPeriodCloseApprovalBridgePort saveBridgePort;
    private final LoadAccountingPeriodCloseApprovalBridgePort loadBridgePort;
    private final DomainEventPublisher domainEventPublisher;

    public AccountingPeriodClosingService(SaveAccountingPeriodCloseJobPort savePort,
                                         LoadAccountingPeriodCloseJobPort loadPort,
                                         List<ClosingStepStrategy> strategies,
                                         ApprovalWorkflowApplicationService approvalWorkflowApplicationService,
                                         SaveAccountingPeriodCloseApprovalBridgePort saveBridgePort,
                                         LoadAccountingPeriodCloseApprovalBridgePort loadBridgePort,
                                         DomainEventPublisher domainEventPublisher) {
        this.savePort = savePort; this.loadPort = loadPort; this.strategies = strategies;
        this.approvalWorkflowApplicationService = approvalWorkflowApplicationService;
        this.saveBridgePort = saveBridgePort; this.loadBridgePort = loadBridgePort;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public PeriodClosingDto start(StartPeriodClosingCommand command) {
        AccountingPeriodCloseJob job = savePort.save(new AccountingPeriodCloseJob(UUID.randomUUID(), command.periodId(), AccountingPeriodCloseStatus.STARTED, Instant.now(), null, command.requestedBy().toString(), null, null));
        var approval = approvalWorkflowApplicationService.create(new com.toltect.hotelplatform.finance.application.command.CreateApprovalRequestCommand(
                command.tenantId(), ApprovalActionType.PERIOD_CLOSING, "ACCOUNTING_PERIOD_CLOSE_JOB", job.id().toString(), "{\"periodId\":\"" + command.periodId() + "\"}", command.requestedBy()));
        saveBridgePort.save(new AccountingPeriodCloseApprovalBridge(UUID.randomUUID(), job.id(), approval.id(), Instant.now(), null));
        domainEventPublisher.publish(new PeriodClosingStartedEvent(job.id(), command.tenantId(), command.periodId(), command.requestedBy(), Instant.now()));
        return toDto(job);
    }

    @Override
    public PeriodClosingDto execute(ExecutePeriodClosingCommand command) {
        AccountingPeriodCloseJob job = loadPort.loadByIdForUpdate(command.closingJobId()).orElseThrow();
        AccountingPeriodCloseApprovalBridge bridge = loadBridgePort.loadByCloseJobId(job.id())
                .orElseThrow(() -> new ConflictException("No approval bridge found for period closing job"));
        var approval = approvalWorkflowApplicationService.list(command.tenantId()).stream()
                .filter(it -> it.id().equals(bridge.approvalRequestId()))
                .findFirst()
                .orElseThrow(() -> new ConflictException("Approval request not found for period closing job"));
        if (approval.status() != ApprovalRequestStatus.APPROVED) {
            throw new ConflictException("Period closing cannot be executed until approval is APPROVED");
        }
        if (job.status() != AccountingPeriodCloseStatus.STARTED) {
            throw new ConflictException("Only STARTED period closing jobs can be executed");
        }
        for (ClosingStepStrategy strategy : strategies) {
            job = strategy.apply(job);
            job = savePort.save(job);
        }
        domainEventPublisher.publish(new PeriodClosingExecutedEvent(job.id(), command.tenantId(), job.periodId(), UUID.fromString(job.requestedBy()), Instant.now()));
        return toDto(job);
    }

    private PeriodClosingDto toDto(AccountingPeriodCloseJob job) {
        return new PeriodClosingDto(job.id(), job.periodId(), job.status().name(), job.startedAt(), job.completedAt(), job.requestedBy());
    }
}
