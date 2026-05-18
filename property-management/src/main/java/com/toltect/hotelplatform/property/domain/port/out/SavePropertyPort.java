package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.Property;

public interface SavePropertyPort {
    Property save(Property property);
}
