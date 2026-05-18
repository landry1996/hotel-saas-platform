package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.InspectionChecklist;

import java.util.Optional;
import java.util.UUID;

public interface LoadInspectionChecklistPort {
    Optional<InspectionChecklist> loadByTaskId(UUID taskId);
}
