package com.toltect.hotelplatform.pricing.application.dto;

import com.toltect.hotelplatform.shared.kernel.money.Money;

import java.time.LocalDate;
import java.util.UUID;

public record EffectiveRateDto(UUID roomTypeId, LocalDate date, Money rate) {}
