package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.dto.DistributionChannelDto;

import java.util.UUID;

public interface UpdateChannelActiveStatusUseCase {
    DistributionChannelDto setActive(UUID channelId, boolean active);
}
