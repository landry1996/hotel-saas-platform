package com.toltect.hotelplatform.revenue.application.service;

import com.toltect.hotelplatform.revenue.application.command.GenerateForecastCommand;
import com.toltect.hotelplatform.revenue.application.dto.DemandForecastDto;
import com.toltect.hotelplatform.revenue.application.dto.ForecastWindowDto;
import com.toltect.hotelplatform.revenue.application.engine.DemandForecastEngine;
import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;
import com.toltect.hotelplatform.revenue.domain.model.ForecastWindow;
import com.toltect.hotelplatform.revenue.domain.port.in.GenerateDemandForecastUseCase;
import com.toltect.hotelplatform.revenue.domain.port.out.SaveDemandForecastPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class DemandForecastService implements GenerateDemandForecastUseCase {

    private final DemandForecastEngine engine;
    private final SaveDemandForecastPort savePort;

    public DemandForecastService(DemandForecastEngine engine, SaveDemandForecastPort savePort) {
        this.engine = engine;
        this.savePort = savePort;
    }

    @Override
    public List<DemandForecastDto> generateForecast(GenerateForecastCommand command) {
        ForecastWindow window = ForecastWindow.of(command.from(), command.to());
        List<DemandForecastDto> results = new ArrayList<>();

        LocalDate current = window.from();
        while (window.contains(current)) {
            DemandForecast forecast = engine.compute(command.roomTypeId(), current, window);
            DemandForecast saved = savePort.save(forecast);
            results.add(toDto(saved));
            current = current.plusDays(1);
        }
        return results;
    }

    private DemandForecastDto toDto(DemandForecast f) {
        return new DemandForecastDto(
                f.id(), f.roomTypeId(), f.forecastDate(),
                new ForecastWindowDto(f.window().from(), f.window().to()),
                f.predictedOccupancyRate(), f.demandLevel(),
                f.confirmedBookings(), f.totalRooms(),
                f.leadTimeFactor(), f.generatedAt());
    }
}
