package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.HousekeepingTask;

public interface SaveHousekeepingTaskPort {
    HousekeepingTask save(HousekeepingTask task);
}
