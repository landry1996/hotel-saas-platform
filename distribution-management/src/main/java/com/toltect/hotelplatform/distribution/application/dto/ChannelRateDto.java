package com.toltect.hotelplatform.distribution.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ChannelRateDto(
        UUID roomTypeId,
        String roomTypeCode,
        LocalDate date,
        BigDecimal rate,
        String currency
) {}
