package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.Outlet;

public interface SaveOutletPort {
    Outlet save(Outlet outlet);
}
