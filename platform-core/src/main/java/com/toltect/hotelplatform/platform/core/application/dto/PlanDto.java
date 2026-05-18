package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.MeterKey;
import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;
import com.toltect.hotelplatform.platform.core.domain.model.SaasPlan;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;

public record PlanDto(
        String code,
        Set<String> features,
        Map<String, Long> meterLimits
) {
    public static PlanDto from(SaasPlan plan) {
        return new PlanDto(
                plan.name(),
                plan.features().stream().map(PlanFeature::name).collect(Collectors.toSet()),
                plan.meterLimits().entrySet().stream()
                        .collect(Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue))
        );
    }

    public static java.util.List<PlanDto> catalog() {
        return Arrays.stream(SaasPlan.values()).map(PlanDto::from).toList();
    }
}
