package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.Outlet;

import java.util.List;
import java.util.UUID;

public interface LoadOutletPort {
    List<Outlet> loadByPropertyId(UUID propertyId);
}
