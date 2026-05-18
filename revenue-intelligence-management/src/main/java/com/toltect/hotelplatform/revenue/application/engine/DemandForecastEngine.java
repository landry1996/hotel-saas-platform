package com.toltect.hotelplatform.revenue.application.engine;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomAvailabilityUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;
import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;
import com.toltect.hotelplatform.revenue.domain.model.ForecastWindow;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Rule-based demand forecasting engine.
 * Computes occupancy from live inventory + confirmed bookings.
 * Designed to be replaceable by an ML model implementing the same contract.
 */
@Component
public class DemandForecastEngine {

    private static final Set<ReservationStatus> ACTIVE_STATUSES = Set.of(
            ReservationStatus.CONFIRMED, ReservationStatus.CHECKED_IN);

    private final RoomLookupUseCase roomLookupUseCase;
    private final RoomAvailabilityUseCase roomAvailabilityUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;

    public DemandForecastEngine(RoomLookupUseCase roomLookupUseCase,
                                RoomAvailabilityUseCase roomAvailabilityUseCase,
                                BookingQueryUseCase bookingQueryUseCase) {
        this.roomLookupUseCase = roomLookupUseCase;
        this.roomAvailabilityUseCase = roomAvailabilityUseCase;
        this.bookingQueryUseCase = bookingQueryUseCase;
    }

    public DemandForecast compute(UUID roomTypeId, LocalDate forecastDate, ForecastWindow window) {
        List<RoomDto> allRooms = roomLookupUseCase.findAll();
        Map<UUID, UUID> roomToType = allRooms.stream()
                .collect(Collectors.toMap(RoomDto::id, RoomDto::roomTypeId));

        List<RoomDto> targetRooms = allRooms.stream()
                .filter(r -> roomTypeId.equals(r.roomTypeId()))
                .toList();

        int totalRooms = targetRooms.size();
        if (totalRooms == 0) {
            return emptyForecast(roomTypeId, forecastDate, window);
        }

        long availableCount = targetRooms.stream()
                .filter(r -> {
                    try {
                        return roomAvailabilityUseCase.isAvailable(r.id(), forecastDate, forecastDate.plusDays(1));
                    } catch (Exception e) {
                        return false;
                    }
                })
                .count();

        int occupiedRooms = totalRooms - (int) availableCount;
        double occupancyRate = (double) occupiedRooms / totalRooms;

        List<ReservationDto> confirmedOnDate = bookingQueryUseCase.listReservations().stream()
                .filter(r -> ACTIVE_STATUSES.contains(r.statut()))
                .filter(r -> isActiveOnDate(r, forecastDate))
                .filter(r -> roomTypeId.equals(roomToType.get(r.roomId())))
                .toList();

        long daysAhead = ChronoUnit.DAYS.between(LocalDate.now(), forecastDate);
        double leadTimeFactor = computeLeadTimeFactor(daysAhead);

        DemandLevel demandLevel = DemandLevel.from(occupancyRate);

        OffsetDateTime now = OffsetDateTime.now();
        return new DemandForecast(
                UUID.randomUUID(), roomTypeId, forecastDate, window,
                occupancyRate, demandLevel,
                confirmedOnDate.size(), totalRooms,
                leadTimeFactor, now, now);
    }

    private boolean isActiveOnDate(ReservationDto r, LocalDate date) {
        return !date.isBefore(r.dateArriveePrevue()) && date.isBefore(r.dateDepartPrevue());
    }

    private double computeLeadTimeFactor(long daysAhead) {
        if (daysAhead > 90) return 0.95;
        if (daysAhead > 30) return 0.98;
        if (daysAhead < 3)  return 1.15;
        if (daysAhead < 7)  return 1.10;
        return 1.00;
    }

    private DemandForecast emptyForecast(UUID roomTypeId, LocalDate forecastDate, ForecastWindow window) {
        OffsetDateTime now = OffsetDateTime.now();
        return new DemandForecast(UUID.randomUUID(), roomTypeId, forecastDate, window,
                0.0, DemandLevel.LOW, 0, 0, 1.0, now, now);
    }
}
