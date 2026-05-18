package com.toltect.hotelplatform.intelligence.domain.event;

import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GuestSegmentUpdatedEvent(
        UUID guestId,
        SegmentType previousSegment,
        SegmentType newSegment,
        int rfmScore,
        String tenantCode,
        Instant occurredAt
) implements DomainEvent {}
