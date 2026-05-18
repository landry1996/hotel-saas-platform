package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.SubmitInspectionCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.InspectionChecklistDto;

import java.util.Optional;
import java.util.UUID;

public interface SubmitInspectionUseCase {
    InspectionChecklistDto submitInspection(SubmitInspectionCommand command);
    Optional<InspectionChecklistDto> findByTaskId(UUID taskId);
}
