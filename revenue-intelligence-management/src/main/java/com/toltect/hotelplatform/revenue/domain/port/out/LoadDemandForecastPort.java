package com.toltect.hotelplatform.revenue.domain.port.out;

import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoadDemandForecastPort {
    List<DemandForecast> loadByRoomTypeAndDateRange(UUID roomTypeId, LocalDate from, LocalDate to);
}
