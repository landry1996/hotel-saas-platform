package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.UpsellSuggestion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadUpsellSuggestionPort {
    Optional<UpsellSuggestion> loadById(UUID suggestionId);
    List<UpsellSuggestion> loadByGuestId(UUID guestId);
}
