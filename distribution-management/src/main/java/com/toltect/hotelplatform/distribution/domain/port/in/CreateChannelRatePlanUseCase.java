package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.command.CreateChannelRatePlanCommand;
import com.toltect.hotelplatform.distribution.application.dto.ChannelRatePlanDto;

public interface CreateChannelRatePlanUseCase {
    ChannelRatePlanDto createRatePlan(CreateChannelRatePlanCommand command);
}
