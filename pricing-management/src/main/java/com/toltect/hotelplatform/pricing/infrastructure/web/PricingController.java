package com.toltect.hotelplatform.pricing.infrastructure.web;

import com.toltect.hotelplatform.pricing.application.command.CreatePricingRuleCommand;
import com.toltect.hotelplatform.pricing.application.dto.EffectiveRateDto;
import com.toltect.hotelplatform.pricing.application.dto.PricingRuleDto;
import com.toltect.hotelplatform.pricing.domain.port.in.CreatePricingRuleUseCase;
import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {
    private final CreatePricingRuleUseCase createPricingRuleUseCase;
    private final PricingQueryUseCase pricingQueryUseCase;

    public PricingController(CreatePricingRuleUseCase createPricingRuleUseCase, PricingQueryUseCase pricingQueryUseCase) {
        this.createPricingRuleUseCase = createPricingRuleUseCase;
        this.pricingQueryUseCase = pricingQueryUseCase;
    }

    @PostMapping("/rules") @ResponseStatus(HttpStatus.CREATED)
    public PricingRuleDto createRule(@Valid @RequestBody CreatePricingRuleCommand command) {
        return createPricingRuleUseCase.create(command);
    }

    @GetMapping("/rules/{id}")
    public ResponseEntity<PricingRuleDto> getRule(@PathVariable UUID id) {
        return pricingQueryUseCase.getRuleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/rules")
    public List<PricingRuleDto> listRules(@RequestParam(required = false) UUID roomTypeId) {
        return roomTypeId != null ? pricingQueryUseCase.listRulesByRoomType(roomTypeId) : pricingQueryUseCase.listRules();
    }

    @GetMapping("/effective-rate")
    public EffectiveRateDto getEffectiveRate(@RequestParam UUID roomTypeId,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                             @RequestParam(defaultValue = "MUR") String currency) {
        return pricingQueryUseCase.getEffectiveRate(roomTypeId, date, currency);
    }
}
