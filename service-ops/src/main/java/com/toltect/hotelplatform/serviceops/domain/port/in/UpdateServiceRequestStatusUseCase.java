package com.toltect.hotelplatform.serviceops.domain.port.in;

import com.toltect.hotelplatform.serviceops.application.dto.ServiceRequestDto;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;

import java.util.UUID;

public interface UpdateServiceRequestStatusUseCase {
    ServiceRequestDto updateStatus(UUID requestId, ServiceRequestStatus newStatus);
}
