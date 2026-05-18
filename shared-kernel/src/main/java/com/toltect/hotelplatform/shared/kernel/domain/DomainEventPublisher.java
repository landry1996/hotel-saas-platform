package com.toltect.hotelplatform.shared.kernel.domain;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}
