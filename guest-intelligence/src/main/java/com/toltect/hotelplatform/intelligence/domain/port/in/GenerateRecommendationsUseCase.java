package com.toltect.hotelplatform.intelligence.domain.port.in;

import com.toltect.hotelplatform.intelligence.application.dto.GuestRecommendationDto;

import java.util.List;
import java.util.UUID;

public interface GenerateRecommendationsUseCase {
    List<GuestRecommendationDto> generate(UUID guestId);
}
