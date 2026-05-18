package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.command.CreateUpsellSuggestionCommand;
import com.toltect.hotelplatform.journey.application.dto.UpsellSuggestionDto;

import java.util.UUID;

public interface UpsellUseCase {
    UpsellSuggestionDto suggestUpsell(CreateUpsellSuggestionCommand command);
    UpsellSuggestionDto acceptSuggestion(UUID suggestionId);
    UpsellSuggestionDto declineSuggestion(UUID suggestionId);
}
