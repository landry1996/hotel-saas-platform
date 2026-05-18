package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.PropertyInventoryShare;

public interface SaveInventorySharePort {
    PropertyInventoryShare save(PropertyInventoryShare share);
}
