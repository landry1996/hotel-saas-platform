package com.toltect.hotelplatform.journey.application.command;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RequestMobileCheckOutCommand(
        UUID reservationId,
        UUID guestId,
        OffsetDateTime requestedCheckoutTime,
        String feedbackNote
) {}
