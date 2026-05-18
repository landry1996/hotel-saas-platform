package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.UpsellSuggestion;

public interface SaveUpsellSuggestionPort {
    UpsellSuggestion save(UpsellSuggestion suggestion);
}
