package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.dto.CommissionEntryDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CommissionTrackingUseCase {
    CommissionEntryDto trackCommission(UUID channelId, String externalRef, BigDecimal baseAmount, String currency);
    List<CommissionEntryDto> listByChannel(UUID channelId);
}
