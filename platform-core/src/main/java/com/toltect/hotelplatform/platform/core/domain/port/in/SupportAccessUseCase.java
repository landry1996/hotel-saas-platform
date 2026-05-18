package com.toltect.hotelplatform.platform.core.domain.port.in;

import com.toltect.hotelplatform.platform.core.application.dto.CreateSupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.application.dto.SupportAccessRequestDto;

import java.util.List;
import java.util.UUID;

public interface SupportAccessUseCase {

    SupportAccessRequestDto requestAccess(UUID requesterUserId, CreateSupportAccessRequestDto request,
                                          String ipAddress, String userAgent);

    SupportAccessRequestDto approveRequest(UUID requestId, UUID approverUserId, String reviewerNote);

    SupportAccessRequestDto rejectRequest(UUID requestId, UUID rejectorUserId, String reviewerNote);

    SupportAccessRequestDto revokeAccess(UUID requestId, UUID revokerUserId, String reason);

    List<SupportAccessRequestDto> listByRequester(UUID requesterUserId);

    List<SupportAccessRequestDto> listByTenant(UUID tenantId);

    List<SupportAccessRequestDto> listPending();

    /** Returns active access for a support agent on a specific tenant, if any. */
    SupportAccessRequestDto findActiveAccess(UUID requesterUserId, UUID tenantId);
}
