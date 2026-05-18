package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.command.CreateDistributionChannelCommand;
import com.toltect.hotelplatform.distribution.application.dto.DistributionChannelDto;

public interface CreateDistributionChannelUseCase {
    DistributionChannelDto createChannel(CreateDistributionChannelCommand command);
}
