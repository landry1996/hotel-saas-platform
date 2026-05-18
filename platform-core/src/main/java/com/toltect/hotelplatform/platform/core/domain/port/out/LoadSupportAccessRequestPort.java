package com.toltect.hotelplatform.platform.core.domain.port.out;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadSupportAccessRequestPort {

    Optional<SupportAccessRequest> findById(UUID id);

    List<SupportAccessRequest> findByRequesterUserId(UUID requesterUserId);

    List<SupportAccessRequest> findByTenantId(UUID tenantId);

    List<SupportAccessRequest> findByStatus(SupportAccessStatus status);

    Optional<SupportAccessRequest> findActiveByRequesterAndTenant(UUID requesterUserId, UUID tenantId);
}
