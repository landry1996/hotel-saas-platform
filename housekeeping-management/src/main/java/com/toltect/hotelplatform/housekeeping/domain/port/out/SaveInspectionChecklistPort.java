package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.InspectionChecklist;

public interface SaveInspectionChecklistPort {
    InspectionChecklist save(InspectionChecklist checklist);
}
