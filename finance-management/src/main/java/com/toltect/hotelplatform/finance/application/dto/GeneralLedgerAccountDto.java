package com.toltect.hotelplatform.finance.application.dto;

import com.toltect.hotelplatform.finance.domain.model.LedgerAccountType;

import java.util.UUID;

public record GeneralLedgerAccountDto(UUID id, String code, String name, LedgerAccountType type, boolean reconcilable, boolean active) {}
