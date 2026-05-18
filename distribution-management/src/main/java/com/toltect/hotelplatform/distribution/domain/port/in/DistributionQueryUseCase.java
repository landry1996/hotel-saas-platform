package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.dto.ChannelRatePlanDto;
import com.toltect.hotelplatform.distribution.application.dto.DistributionChannelDto;

import java.util.List;
import java.util.UUID;

public interface DistributionQueryUseCase {
    List<DistributionChannelDto> listChannels();
    List<ChannelRatePlanDto> listRatePlansByChannel(UUID channelId);
}
