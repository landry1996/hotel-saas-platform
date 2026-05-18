package com.toltect.hotelplatform.workflow.application.command;

import java.util.UUID;

public record StartBookingCancellationSagaCommand(
        UUID reservationId,
        UUID guestId,
        String cancellationReason,
        int pointsEarned,
        String tenantCode
) {}
