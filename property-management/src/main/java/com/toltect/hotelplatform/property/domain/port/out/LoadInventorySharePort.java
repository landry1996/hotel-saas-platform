package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.PropertyInventoryShare;

import java.util.List;
import java.util.UUID;

public interface LoadInventorySharePort {
    List<PropertyInventoryShare> loadBySourcePropertyId(UUID sourcePropertyId);
    List<PropertyInventoryShare> loadByTargetPropertyId(UUID targetPropertyId);
    List<PropertyInventoryShare> loadActiveBySourcePropertyId(UUID sourcePropertyId);
}
