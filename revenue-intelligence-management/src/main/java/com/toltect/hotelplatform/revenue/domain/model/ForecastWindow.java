package com.toltect.hotelplatform.revenue.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ForecastWindow(LocalDate from, LocalDate to) {

    public ForecastWindow {
        if (from.isAfter(to)) throw new IllegalArgumentException("ForecastWindow.from must be <= to");
    }

    public int days() {
        return (int) ChronoUnit.DAYS.between(from, to);
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    public static ForecastWindow of(LocalDate from, LocalDate to) {
        return new ForecastWindow(from, to);
    }

    public static ForecastWindow nextDays(int days) {
        LocalDate today = LocalDate.now();
        return new ForecastWindow(today, today.plusDays(days));
    }
}
