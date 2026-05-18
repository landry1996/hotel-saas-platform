package com.toltect.hotelplatform.intelligence.application.dto;

import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestSegmentDto(
        UUID id,
        UUID guestId,
        SegmentType segment,
        int rfmScore,
        int recencyScore,
        int frequencyScore,
        int monetaryScore,
        OffsetDateTime computedAt,
        OffsetDateTime validUntil
) {}
