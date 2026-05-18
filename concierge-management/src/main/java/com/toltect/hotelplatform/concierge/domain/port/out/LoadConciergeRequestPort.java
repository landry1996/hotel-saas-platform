package com.toltect.hotelplatform.concierge.domain.port.out;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadConciergeRequestPort {
    Optional<ConciergeRequest> loadById(UUID id);
    List<ConciergeRequest> loadAll();
}
