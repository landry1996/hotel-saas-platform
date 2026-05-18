package com.toltect.hotelplatform.revenue.domain.port.in;

import com.toltect.hotelplatform.revenue.application.command.GenerateForecastCommand;
import com.toltect.hotelplatform.revenue.application.dto.DemandForecastDto;

import java.util.List;

public interface GenerateDemandForecastUseCase {
    List<DemandForecastDto> generateForecast(GenerateForecastCommand command);
}
