package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.Property;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadPropertyPort {
    Optional<Property> loadById(UUID id);
    Optional<Property> loadByTenantId(UUID tenantId);
    List<Property> loadByGroupId(UUID groupId);
    List<Property> loadAll();
}
