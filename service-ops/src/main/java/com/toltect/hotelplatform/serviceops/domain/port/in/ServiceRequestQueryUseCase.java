package com.toltect.hotelplatform.serviceops.domain.port.in;

import com.toltect.hotelplatform.serviceops.application.dto.ServiceRequestDto;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRequestQueryUseCase {
    Optional<ServiceRequestDto> findById(UUID id);
    List<ServiceRequestDto> listAll();
    List<ServiceRequestDto> listByStatus(ServiceRequestStatus status);
}
