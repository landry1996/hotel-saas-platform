package com.toltect.hotelplatform.pricing.domain.port.in;

import com.toltect.hotelplatform.pricing.application.dto.EffectiveRateDto;
import com.toltect.hotelplatform.pricing.application.dto.PricingRuleDto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PricingQueryUseCase {
    Optional<PricingRuleDto> getRuleById(UUID id);
    List<PricingRuleDto> listRules();
    List<PricingRuleDto> listRulesByRoomType(UUID roomTypeId);
    EffectiveRateDto getEffectiveRate(UUID roomTypeId, LocalDate date, String currency);
}
