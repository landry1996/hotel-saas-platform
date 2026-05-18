package com.toltect.hotelplatform.serviceops.domain.port.out;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequest;

public interface SaveServiceRequestPort {
    ServiceRequest save(ServiceRequest request);
}
