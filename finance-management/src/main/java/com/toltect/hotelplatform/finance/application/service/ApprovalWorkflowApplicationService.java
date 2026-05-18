package com.toltect.hotelplatform.finance.application.service;

import com.toltect.hotelplatform.finance.application.command.ApproveRequestCommand;
import com.toltect.hotelplatform.finance.application.command.CreateApprovalRequestCommand;
import com.toltect.hotelplatform.finance.application.command.RejectRequestCommand;
import com.toltect.hotelplatform.finance.application.dto.ApprovalRequestDto;
import com.toltect.hotelplatform.finance.domain.event.ApprovalApprovedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRejectedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRequestedEvent;
import com.toltect.hotelplatform.finance.domain.model.ApprovalRequest;
import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.finance.domain.port.in.ApprovalWorkflowUseCase;
import com.toltect.hotelplatform.finance.domain.port.out.SaveApprovalRequestPort;
import com.toltect.hotelplatform.finance.domain.strategy.ApprovalRequirementStrategy;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.exception.ConflictException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApprovalWorkflowApplicationService implements ApprovalWorkflowUseCase {
    private final SaveApprovalRequestPort saveApprovalRequestPort;
    private final ApprovalRequirementStrategy approvalRequirementStrategy;
    private final DomainEventPublisher domainEventPublisher;

    public ApprovalWorkflowApplicationService(SaveApprovalRequestPort saveApprovalRequestPort,
                                              ApprovalRequirementStrategy approvalRequirementStrategy,
                                              DomainEventPublisher domainEventPublisher) {
        this.saveApprovalRequestPort = saveApprovalRequestPort;
        this.approvalRequirementStrategy = approvalRequirementStrategy;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public ApprovalRequestDto create(CreateApprovalRequestCommand command) {
        if (!approvalRequirementStrategy.requiresFourEyes(command.actionType())) {
            throw new ConflictException("The requested action does not require four-eyes approval");
        }
        ApprovalRequest request = new ApprovalRequest(UUID.randomUUID(), command.tenantId(), command.actionType(), command.resourceType(), command.resourceId(), command.payloadJson(), command.requestedBy(), null, ApprovalRequestStatus.PENDING, Instant.now(), null, null);
        ApprovalRequest saved = saveApprovalRequestPort.save(request);
        domainEventPublisher.publish(new ApprovalRequestedEvent(saved.id(), saved.tenantId(), saved.actionType(), saved.resourceType(), saved.resourceId(), saved.status(), saved.requestedBy(), Instant.now(), saved.resourceType()));
        return toDto(saved);
    }

    @Override
    public ApprovalRequestDto approve(ApproveRequestCommand command) {
        ApprovalRequest current = saveApprovalRequestPort.findByIdForUpdate(command.approvalRequestId()).orElseThrow(() -> new ConflictException("Approval request not found"));
        if (current.requestedBy().equals(command.approverId())) {
            throw new ConflictException("Requester cannot approve their own sensitive action");
        }
        if (current.status() != ApprovalRequestStatus.PENDING) {
            throw new ConflictException("Only PENDING approval requests can be approved");
        }
        ApprovalRequest updated = new ApprovalRequest(current.id(), current.tenantId(), current.actionType(), current.resourceType(), current.resourceId(), current.payloadJson(), current.requestedBy(), command.approverId(), ApprovalRequestStatus.APPROVED, current.requestedAt(), Instant.now(), command.note());
        ApprovalRequest saved = saveApprovalRequestPort.save(updated);
        domainEventPublisher.publish(new ApprovalApprovedEvent(saved.id(), saved.tenantId(), saved.actionType(), saved.resourceType(), saved.resourceId(), saved.status(), command.approverId(), Instant.now()));
        return toDto(saved);
    }

    @Override
    public ApprovalRequestDto reject(RejectRequestCommand command) {
        ApprovalRequest current = saveApprovalRequestPort.findByIdForUpdate(command.approvalRequestId()).orElseThrow(() -> new ConflictException("Approval request not found"));
        if (current.requestedBy().equals(command.approverId())) {
            throw new ConflictException("Requester cannot reject their own sensitive action");
        }
        if (current.status() != ApprovalRequestStatus.PENDING) {
            throw new ConflictException("Only PENDING approval requests can be rejected");
        }
        ApprovalRequest updated = new ApprovalRequest(current.id(), current.tenantId(), current.actionType(), current.resourceType(), current.resourceId(), current.payloadJson(), current.requestedBy(), command.approverId(), ApprovalRequestStatus.REJECTED, current.requestedAt(), Instant.now(), command.note());
        ApprovalRequest saved = saveApprovalRequestPort.save(updated);
        domainEventPublisher.publish(new ApprovalRejectedEvent(saved.id(), saved.tenantId(), saved.actionType(), saved.resourceType(), saved.resourceId(), saved.status(), command.approverId(), Instant.now()));
        return toDto(saved);
    }

    @Override
    public List<ApprovalRequestDto> list(UUID tenantId) {
        return saveApprovalRequestPort.findByTenantId(tenantId).stream().map(this::toDto).toList();
    }

    private ApprovalRequestDto toDto(ApprovalRequest request) {
        return new ApprovalRequestDto(request.id(), request.tenantId(), request.actionType(), request.resourceType(), request.resourceId(), request.requestedBy(), request.approverId(), request.status(), request.requestedAt(), request.decidedAt(), request.decisionNote());
    }
}
