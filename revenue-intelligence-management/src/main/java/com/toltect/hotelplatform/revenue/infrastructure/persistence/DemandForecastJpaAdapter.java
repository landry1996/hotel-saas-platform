package com.toltect.hotelplatform.revenue.infrastructure.persistence;

import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;
import com.toltect.hotelplatform.revenue.domain.model.ForecastWindow;
import com.toltect.hotelplatform.revenue.domain.port.out.LoadDemandForecastPort;
import com.toltect.hotelplatform.revenue.domain.port.out.SaveDemandForecastPort;
import com.toltect.hotelplatform.revenue.infrastructure.persistence.entity.DemandForecastJpaEntity;
import com.toltect.hotelplatform.revenue.infrastructure.persistence.repository.DemandForecastJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class DemandForecastJpaAdapter implements SaveDemandForecastPort, LoadDemandForecastPort {

    private final DemandForecastJpaRepository repo;

    public DemandForecastJpaAdapter(DemandForecastJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public DemandForecast save(DemandForecast f) {
        return toDomain(repo.save(toEntity(f)));
    }

    @Override
    public List<DemandForecast> loadByRoomTypeAndDateRange(UUID roomTypeId, LocalDate from, LocalDate to) {
        return repo.findByRoomTypeIdAndForecastDateBetween(roomTypeId, from, to)
                .stream().map(this::toDomain).toList();
    }

    private DemandForecast toDomain(DemandForecastJpaEntity e) {
        return new DemandForecast(
                e.getId(), e.getRoomTypeId(), e.getForecastDate(),
                ForecastWindow.of(e.getWindowFrom(), e.getWindowTo()),
                e.getPredictedOccupancyRate(), e.getDemandLevel(),
                e.getConfirmedBookings(), e.getTotalRooms(),
                e.getLeadTimeFactor(), e.getGeneratedAt(), e.getCreatedAt());
    }

    private DemandForecastJpaEntity toEntity(DemandForecast f) {
        DemandForecastJpaEntity e = new DemandForecastJpaEntity();
        e.setId(f.id()); e.setRoomTypeId(f.roomTypeId()); e.setForecastDate(f.forecastDate());
        e.setWindowFrom(f.window().from()); e.setWindowTo(f.window().to());
        e.setPredictedOccupancyRate(f.predictedOccupancyRate()); e.setDemandLevel(f.demandLevel());
        e.setConfirmedBookings(f.confirmedBookings()); e.setTotalRooms(f.totalRooms());
        e.setLeadTimeFactor(f.leadTimeFactor());
        e.setGeneratedAt(f.generatedAt()); e.setCreatedAt(f.createdAt());
        return e;
    }
}
