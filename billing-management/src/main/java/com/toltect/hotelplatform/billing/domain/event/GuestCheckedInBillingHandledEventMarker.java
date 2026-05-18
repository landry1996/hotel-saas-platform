package com.toltect.hotelplatform.billing.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GuestCheckedInBillingHandledEventMarker(UUID stayId, Instant occurredAt) implements DomainEvent {
}
