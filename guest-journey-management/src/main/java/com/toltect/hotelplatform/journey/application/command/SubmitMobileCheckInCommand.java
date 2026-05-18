package com.toltect.hotelplatform.journey.application.command;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SubmitMobileCheckInCommand(
        UUID reservationId,
        UUID guestId,
        OffsetDateTime estimatedArrivalTime,
        boolean documentVerified,
        String preferenceNotes
) {}
