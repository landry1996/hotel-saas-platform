package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessScope;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSupportAccessRequestDto(
        @NotNull UUID tenantId,
        @NotNull SupportAccessScope scope,
        @NotNull @Size(min = 20, max = 2000) String justification
) {}
