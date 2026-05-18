package com.toltect.hotelplatform.pricing.application.service;

import com.toltect.hotelplatform.pricing.application.command.CreatePricingRuleCommand;
import com.toltect.hotelplatform.pricing.application.dto.EffectiveRateDto;
import com.toltect.hotelplatform.pricing.application.dto.PricingRuleDto;
import com.toltect.hotelplatform.pricing.domain.model.PricingRule;
import com.toltect.hotelplatform.pricing.domain.port.in.CreatePricingRuleUseCase;
import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import com.toltect.hotelplatform.pricing.domain.port.out.LoadPricingRulePort;
import com.toltect.hotelplatform.pricing.domain.port.out.SavePricingRulePort;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.money.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PricingApplicationService implements CreatePricingRuleUseCase, PricingQueryUseCase {
    private final SavePricingRulePort savePort;
    private final LoadPricingRulePort loadPort;

    public PricingApplicationService(SavePricingRulePort savePort, LoadPricingRulePort loadPort) {
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    @Override
    public PricingRuleDto create(CreatePricingRuleCommand command) {
        if (command.validTo().isBefore(command.validFrom())) {
            throw new BusinessException("La date de fin doit être postérieure à la date de début.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        BigDecimal modifier = command.modifier() != null ? command.modifier() : BigDecimal.ZERO;
        PricingRule rule = new PricingRule(UUID.randomUUID(), command.roomTypeId(), command.name(),
                command.type(), command.baseRate(), modifier, command.validFrom(), command.validTo(), true, now, now);
        return toDto(savePort.save(rule));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PricingRuleDto> getRuleById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PricingRuleDto> listRules() {
        return loadPort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PricingRuleDto> listRulesByRoomType(UUID roomTypeId) {
        return loadPort.loadByRoomTypeId(roomTypeId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EffectiveRateDto getEffectiveRate(UUID roomTypeId, LocalDate date, String currency) {
        List<PricingRule> rules = loadPort.loadActiveByRoomTypeAndDate(roomTypeId, date);
        BigDecimal amount = rules.stream()
                .filter(r -> r.type().name().equals("BASE_RATE"))
                .findFirst()
                .map(r -> r.baseRate().add(r.modifier()))
                .orElseGet(() -> rules.stream()
                        .findFirst()
                        .map(r -> r.baseRate().add(r.modifier()))
                        .orElse(BigDecimal.ZERO));
        return new EffectiveRateDto(roomTypeId, date, new Money(amount, Currency.getInstance(currency)));
    }

    private PricingRuleDto toDto(PricingRule r) {
        return new PricingRuleDto(r.id(), r.roomTypeId(), r.name(), r.type(), r.baseRate(),
                r.modifier(), r.validFrom(), r.validTo(), r.active(), r.createdAt(), r.updatedAt());
    }
}
