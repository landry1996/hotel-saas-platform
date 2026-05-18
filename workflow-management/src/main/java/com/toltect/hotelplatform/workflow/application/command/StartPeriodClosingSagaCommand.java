package com.toltect.hotelplatform.workflow.application.command;

import java.util.UUID;

public record StartPeriodClosingSagaCommand(
        UUID tenantId,
        UUID periodId,
        UUID requestedBy,
        String periodFrom,
        String periodTo,
        String tenantCode
) {}
