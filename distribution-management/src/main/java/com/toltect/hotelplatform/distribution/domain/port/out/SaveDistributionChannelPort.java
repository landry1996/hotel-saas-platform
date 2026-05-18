package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;

public interface SaveDistributionChannelPort {
    DistributionChannel save(DistributionChannel channel);
}
