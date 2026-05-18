package com.toltect.hotelplatform.pricing.domain.port.out;

import com.toltect.hotelplatform.pricing.domain.model.PricingRule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadPricingRulePort {
    Optional<PricingRule> loadById(UUID id);
    List<PricingRule> loadAll();
    List<PricingRule> loadByRoomTypeId(UUID roomTypeId);
    List<PricingRule> loadActiveByRoomTypeAndDate(UUID roomTypeId, LocalDate date);
}
