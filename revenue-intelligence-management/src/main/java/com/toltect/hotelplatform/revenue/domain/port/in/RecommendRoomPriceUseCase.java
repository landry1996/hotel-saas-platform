package com.toltect.hotelplatform.revenue.domain.port.in;

import com.toltect.hotelplatform.revenue.application.command.RequestPriceRecommendationCommand;
import com.toltect.hotelplatform.revenue.application.dto.ForecastWindowDto;
import com.toltect.hotelplatform.revenue.application.dto.RevenueRecommendationDto;

import java.util.List;
import java.util.UUID;

public interface RecommendRoomPriceUseCase {
    RevenueRecommendationDto recommendPrice(RequestPriceRecommendationCommand command);
    List<RevenueRecommendationDto> recommendPriceRange(UUID roomTypeId, ForecastWindowDto window, String currency);
}
