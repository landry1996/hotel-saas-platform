package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.dto.RateParityAlertDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RateParityCheckUseCase {
    List<RateParityAlertDto> checkParity(UUID channelId, UUID roomTypeId, LocalDate from, LocalDate to, String currency);
    List<RateParityAlertDto> listAlerts(UUID channelId);
}
