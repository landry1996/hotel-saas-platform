package com.toltect.hotelplatform.serviceops.domain.port.out;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequest;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadServiceRequestPort {
    Optional<ServiceRequest> loadById(UUID id);
    List<ServiceRequest> loadAll();
    List<ServiceRequest> loadByStatus(ServiceRequestStatus status);
}
