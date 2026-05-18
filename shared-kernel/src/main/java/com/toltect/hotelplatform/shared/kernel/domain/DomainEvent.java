package com.toltect.hotelplatform.shared.kernel.domain;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredAt();
}
