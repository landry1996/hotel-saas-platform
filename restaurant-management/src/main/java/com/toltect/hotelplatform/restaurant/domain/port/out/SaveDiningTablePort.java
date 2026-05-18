package com.toltect.hotelplatform.restaurant.domain.port.out;

import com.toltect.hotelplatform.restaurant.domain.model.DiningTable;

public interface SaveDiningTablePort {
    DiningTable save(DiningTable table);
}
