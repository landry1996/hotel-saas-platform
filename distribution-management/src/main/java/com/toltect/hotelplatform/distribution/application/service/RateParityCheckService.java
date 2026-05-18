package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.dto.RateParityAlertDto;
import com.toltect.hotelplatform.distribution.domain.event.RateParityAlertRaisedEvent;
import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;
import com.toltect.hotelplatform.distribution.domain.model.RateParityAlert;
import com.toltect.hotelplatform.distribution.domain.port.in.RateParityCheckUseCase;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadChannelRatePlanPort;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadDistributionChannelPort;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadRateParityAlertPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveRateParityAlertPort;
import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class RateParityCheckService implements RateParityCheckUseCase {

    private static final BigDecimal PARITY_THRESHOLD = new BigDecimal("0.05");

    private final LoadDistributionChannelPort loadChannelPort;
    private final LoadChannelRatePlanPort loadRatePlanPort;
    private final PricingQueryUseCase pricingQueryUseCase;
    private final SaveRateParityAlertPort saveAlertPort;
    private final LoadRateParityAlertPort loadAlertPort;
    private final ApplicationEventPublisher eventPublisher;


    @Override
    public List<RateParityAlertDto> checkParity(UUID channelId, UUID roomTypeId,
                                                 LocalDate from, LocalDate to, String currency) {
        loadChannelPort.loadById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));

        BigDecimal channelRate = loadRatePlanPort.loadByChannelId(channelId).stream()
                .filter(rp -> rp.active() && rp.roomTypeId().equals(roomTypeId))
                .findFirst()
                .map(ChannelRatePlan::rate)
                .orElseThrow(() -> new NotFoundException(
                        "No active rate plan for channel " + channelId + " / roomType " + roomTypeId));

        List<RateParityAlertDto> alerts = new ArrayList<>();
        LocalDate current = from;
        while (!current.isAfter(to)) {
            try {
                BigDecimal refRate = pricingQueryUseCase
                        .getEffectiveRate(roomTypeId, current, currency)
                        .rate().amount();

                if (refRate.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal deviation = channelRate.subtract(refRate).abs()
                            .divide(refRate, 4, RoundingMode.HALF_UP);

                    if (deviation.compareTo(PARITY_THRESHOLD) > 0) {
                        OffsetDateTime now = OffsetDateTime.now();
                        RateParityAlert alert = new RateParityAlert(
                                UUID.randomUUID(), channelId, roomTypeId, current,
                                channelRate, refRate, currency,
                                deviation.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP),
                                now, now);
                        RateParityAlert saved = saveAlertPort.save(alert);
                        alerts.add(toDto(saved));

                        eventPublisher.publishEvent(new RateParityAlertRaisedEvent(
                                saved.id(), channelId, roomTypeId, current,
                                saved.deviationPercent(), now));
                    }
                }
            } catch (NotFoundException e) {
                throw e;
            } catch (Exception ignored) {
            }
            current = current.plusDays(1);
        }
        return alerts;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RateParityAlertDto> listAlerts(UUID channelId) {
        return loadAlertPort.loadByChannelId(channelId).stream().map(this::toDto).toList();
    }

    private RateParityAlertDto toDto(RateParityAlert a) {
        return new RateParityAlertDto(a.id(), a.channelId(), a.roomTypeId(), a.date(),
                a.channelRate(), a.referenceRate(), a.currency(), a.deviationPercent(), a.alertedAt());
    }
}
