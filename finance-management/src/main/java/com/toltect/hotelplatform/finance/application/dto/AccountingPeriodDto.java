package com.toltect.hotelplatform.finance.application.dto;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodStatus;

import java.time.LocalDate;
import java.util.UUID;

public record AccountingPeriodDto(UUID id, String code, LocalDate startDate, LocalDate endDate, AccountingPeriodStatus status) {}
