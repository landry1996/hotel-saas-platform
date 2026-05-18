package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;

public interface SaveChannelRatePlanPort {
    ChannelRatePlan save(ChannelRatePlan ratePlan);
}
