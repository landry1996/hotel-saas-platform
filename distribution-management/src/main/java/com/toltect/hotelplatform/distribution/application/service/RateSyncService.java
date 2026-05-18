package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.command.TriggerRateSyncCommand;
import com.toltect.hotelplatform.distribution.application.dto.ChannelRateDto;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;
import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;
import com.toltect.hotelplatform.distribution.domain.model.SyncStatus;
import com.toltect.hotelplatform.distribution.domain.port.in.RateSyncUseCase;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadDistributionChannelPort;
import com.toltect.hotelplatform.distribution.infrastructure.channel.ChannelAdapterRegistry;
import com.toltect.hotelplatform.pricing.application.dto.EffectiveRateDto;
import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RateSyncService implements RateSyncUseCase {

    private final LoadDistributionChannelPort loadChannelPort;
    private final PricingQueryUseCase pricingQueryUseCase;
    private final ChannelAdapterRegistry adapterRegistry;

    @Override
    public SyncResultDto syncRates(TriggerRateSyncCommand command) {
        DistributionChannel channel = loadChannelPort.loadById(command.channelId())
                .orElseThrow(() -> new NotFoundException("Channel not found: " + command.channelId()));

        if (!channel.active()) {
            return new SyncResultDto(SyncStatus.FAILED, 0, 1,
                    List.of("Channel is inactive"), OffsetDateTime.now());
        }

        if (!adapterRegistry.hasAdapter(channel.externalCode())) {
            return new SyncResultDto(SyncStatus.FAILED, 0, 1,
                    List.of("No connectivity adapter registered for provider: " + channel.externalCode()),
                    OffsetDateTime.now());
        }

        List<ChannelRateDto> rates = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        LocalDate current = command.from();
        while (!current.isAfter(command.to())) {
            try {
                EffectiveRateDto effective = pricingQueryUseCase.getEffectiveRate(
                        command.roomTypeId(), current, command.currency());
                rates.add(new ChannelRateDto(
                        command.roomTypeId(),
                        command.roomTypeId().toString(),
                        current,
                        effective.rate().amount(),
                        effective.rate().currency().getCurrencyCode()));
            } catch (Exception e) {
                errors.add("Rate for " + current + ": " + e.getMessage());
            }
            current = current.plusDays(1);
        }

        try {
            SyncResultDto result = adapterRegistry.getAdapter(channel.externalCode()).pushRates(rates);
            if (!errors.isEmpty()) {
                return new SyncResultDto(SyncStatus.PARTIAL, result.itemsProcessed(),
                        errors.size(), errors, result.syncedAt());
            }
            return result;
        } catch (Exception e) {
            errors.add("Push failed: " + e.getMessage());
            return new SyncResultDto(SyncStatus.FAILED, 0, errors.size(), errors, OffsetDateTime.now());
        }
    }
}
