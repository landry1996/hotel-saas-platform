package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;

import java.util.List;
import java.util.UUID;

public interface LoadChannelRatePlanPort {
    List<ChannelRatePlan> loadByChannelId(UUID channelId);
}
