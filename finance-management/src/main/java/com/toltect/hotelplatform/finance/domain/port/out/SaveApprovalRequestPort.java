package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.ApprovalRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaveApprovalRequestPort {
    ApprovalRequest save(ApprovalRequest request);
    Optional<ApprovalRequest> findById(UUID id);
    Optional<ApprovalRequest> findByIdForUpdate(UUID id);
    List<ApprovalRequest> findByTenantId(UUID tenantId);
}
