package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.RateParityAlert;

import java.util.List;
import java.util.UUID;

public interface LoadRateParityAlertPort {
    List<RateParityAlert> loadByChannelId(UUID channelId);
}
