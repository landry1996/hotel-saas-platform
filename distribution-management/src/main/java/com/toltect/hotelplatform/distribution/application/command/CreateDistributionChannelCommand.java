package com.toltect.hotelplatform.distribution.application.command;

import com.toltect.hotelplatform.distribution.domain.model.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDistributionChannelCommand(
        @NotBlank String name,
        @NotNull ChannelType type,
        String externalCode
) {}
