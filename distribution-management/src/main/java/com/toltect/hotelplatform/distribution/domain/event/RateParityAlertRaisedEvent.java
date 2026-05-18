package com.toltect.hotelplatform.distribution.domain.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RateParityAlertRaisedEvent(
        UUID alertId,
        UUID channelId,
        UUID roomTypeId,
        LocalDate date,
        BigDecimal deviationPercent,
        OffsetDateTime occurredAt
) {}
