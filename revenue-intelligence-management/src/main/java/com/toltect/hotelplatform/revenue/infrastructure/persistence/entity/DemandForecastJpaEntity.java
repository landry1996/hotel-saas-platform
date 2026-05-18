package com.toltect.hotelplatform.revenue.infrastructure.persistence.entity;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "demand_forecast",
        indexes = {
                @Index(name = "idx_df_room_type_date", columnList = "room_type_id, forecast_date")
        })
public class DemandForecastJpaEntity {

    @Id private UUID id;
    @Column(name = "room_type_id", nullable = false) private UUID roomTypeId;
    @Column(name = "forecast_date", nullable = false) private LocalDate forecastDate;
    @Column(name = "window_from", nullable = false) private LocalDate windowFrom;
    @Column(name = "window_to", nullable = false) private LocalDate windowTo;
    @Column(name = "predicted_occupancy_rate", nullable = false) private double predictedOccupancyRate;
    @Enumerated(EnumType.STRING) @Column(name = "demand_level", nullable = false, length = 10) private DemandLevel demandLevel;
    @Column(name = "confirmed_bookings", nullable = false) private int confirmedBookings;
    @Column(name = "total_rooms", nullable = false) private int totalRooms;
    @Column(name = "lead_time_factor", nullable = false) private double leadTimeFactor;
    @Column(name = "generated_at", nullable = false) private OffsetDateTime generatedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getRoomTypeId() { return roomTypeId; } public void setRoomTypeId(UUID roomTypeId) { this.roomTypeId = roomTypeId; }
    public LocalDate getForecastDate() { return forecastDate; } public void setForecastDate(LocalDate forecastDate) { this.forecastDate = forecastDate; }
    public LocalDate getWindowFrom() { return windowFrom; } public void setWindowFrom(LocalDate windowFrom) { this.windowFrom = windowFrom; }
    public LocalDate getWindowTo() { return windowTo; } public void setWindowTo(LocalDate windowTo) { this.windowTo = windowTo; }
    public double getPredictedOccupancyRate() { return predictedOccupancyRate; } public void setPredictedOccupancyRate(double predictedOccupancyRate) { this.predictedOccupancyRate = predictedOccupancyRate; }
    public DemandLevel getDemandLevel() { return demandLevel; } public void setDemandLevel(DemandLevel demandLevel) { this.demandLevel = demandLevel; }
    public int getConfirmedBookings() { return confirmedBookings; } public void setConfirmedBookings(int confirmedBookings) { this.confirmedBookings = confirmedBookings; }
    public int getTotalRooms() { return totalRooms; } public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }
    public double getLeadTimeFactor() { return leadTimeFactor; } public void setLeadTimeFactor(double leadTimeFactor) { this.leadTimeFactor = leadTimeFactor; }
    public OffsetDateTime getGeneratedAt() { return generatedAt; } public void setGeneratedAt(OffsetDateTime generatedAt) { this.generatedAt = generatedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
