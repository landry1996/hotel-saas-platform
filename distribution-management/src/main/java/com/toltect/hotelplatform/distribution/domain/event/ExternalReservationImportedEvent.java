package com.toltect.hotelplatform.distribution.domain.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ExternalReservationImportedEvent(
        UUID externalReservationId,
        UUID channelId,
        String externalRef,
        String guestEmail,
        OffsetDateTime occurredAt
) {}
