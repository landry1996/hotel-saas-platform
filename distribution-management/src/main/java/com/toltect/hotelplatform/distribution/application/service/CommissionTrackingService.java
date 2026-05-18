package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.dto.CommissionEntryDto;
import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;
import com.toltect.hotelplatform.distribution.domain.model.CommissionEntry;
import com.toltect.hotelplatform.distribution.domain.model.CommissionStatus;
import com.toltect.hotelplatform.distribution.domain.port.in.CommissionTrackingUseCase;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadChannelRatePlanPort;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadCommissionEntryPort;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadDistributionChannelPort;
import com.toltect.hotelplatform.distribution.domain.port.out.SaveCommissionEntryPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CommissionTrackingService implements CommissionTrackingUseCase {

    private final LoadDistributionChannelPort loadChannelPort;
    private final LoadChannelRatePlanPort loadRatePlanPort;
    private final SaveCommissionEntryPort saveCommissionPort;
    private final LoadCommissionEntryPort loadCommissionPort;

    @Override
    public CommissionEntryDto trackCommission(UUID channelId, String externalRef,
                                              BigDecimal baseAmount, String currency) {
        loadChannelPort.loadById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));

        BigDecimal commissionRate = loadRatePlanPort.loadByChannelId(channelId).stream()
                .filter(ChannelRatePlan::active)
                .findFirst()
                .map(ChannelRatePlan::commissionRate)
                .orElse(BigDecimal.ZERO);

        BigDecimal commissionAmount = baseAmount.multiply(commissionRate)
                .setScale(2, RoundingMode.HALF_UP);

        OffsetDateTime now = OffsetDateTime.now();
        CommissionEntry entry = new CommissionEntry(
                UUID.randomUUID(), channelId, externalRef,
                baseAmount, commissionRate, commissionAmount, currency,
                YearMonth.now().toString(), CommissionStatus.PENDING, now, now);

        return toDto(saveCommissionPort.save(entry));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommissionEntryDto> listByChannel(UUID channelId) {
        return loadCommissionPort.loadByChannelId(channelId).stream().map(this::toDto).toList();
    }

    private CommissionEntryDto toDto(CommissionEntry e) {
        return new CommissionEntryDto(e.id(), e.channelId(), e.externalRef(), e.baseAmount(),
                e.commissionRate(), e.commissionAmount(), e.currency(), e.billingPeriod(),
                e.status(), e.createdAt());
    }
}
