package com.toltect.hotelplatform.housekeeping.application.command;

import com.toltect.hotelplatform.housekeeping.application.dto.ChecklistItemDto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SubmitInspectionCommand(
        @NotNull UUID taskId,
        @NotNull UUID inspectorId,
        @NotEmpty List<ChecklistItemDto> items,
        String remarks
) {}
