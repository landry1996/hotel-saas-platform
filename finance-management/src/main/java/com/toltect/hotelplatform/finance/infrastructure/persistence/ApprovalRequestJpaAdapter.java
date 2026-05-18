package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.ApprovalRequest;
import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.finance.domain.port.out.SaveApprovalRequestPort;
import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.ApprovalRequestJpaEntity;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.ApprovalRequestJpaRepository;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ApprovalRequestJpaAdapter implements SaveApprovalRequestPort {
    private final ApprovalRequestJpaRepository repository;

    public ApprovalRequestJpaAdapter(ApprovalRequestJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public ApprovalRequest save(ApprovalRequest request) {
        ApprovalRequestJpaEntity entity = new ApprovalRequestJpaEntity();
        entity.setId(request.id());
        entity.setTenantId(request.tenantId());
        entity.setActionType(request.actionType().name());
        entity.setResourceType(request.resourceType());
        entity.setResourceId(request.resourceId());
        entity.setPayloadJson(request.payloadJson());
        entity.setRequestedBy(request.requestedBy());
        entity.setApproverId(request.approverId());
        entity.setStatus(request.status().name());
        entity.setRequestedAt(request.requestedAt());
        entity.setDecidedAt(request.decidedAt());
        entity.setDecisionNote(request.decisionNote());
        repository.save(entity);
        return request;
    }

    @Override
    public Optional<ApprovalRequest> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<ApprovalRequest> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id).map(this::toDomain);
    }

    @Override
    public List<ApprovalRequest> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).toList();
    }

    private ApprovalRequest toDomain(ApprovalRequestJpaEntity entity) {
        return new ApprovalRequest(entity.getId(), entity.getTenantId(), ApprovalActionType.valueOf(entity.getActionType()), entity.getResourceType(), entity.getResourceId(), entity.getPayloadJson(), entity.getRequestedBy(), entity.getApproverId(), ApprovalRequestStatus.valueOf(entity.getStatus()), entity.getRequestedAt(), entity.getDecidedAt(), entity.getDecisionNote());
    }
}
