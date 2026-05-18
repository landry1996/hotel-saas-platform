package com.toltect.hotelplatform.workflow.application.command;

import java.util.UUID;

public record StartCheckInSagaCommand(
        UUID reservationId,
        UUID stayId,
        UUID guestId,
        String amount,
        String currency,
        String tenantCode
) {}
