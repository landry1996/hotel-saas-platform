package com.toltect.hotelplatform.revenue.domain.port.out;

import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;

public interface SaveDemandForecastPort {
    DemandForecast save(DemandForecast forecast);
}
