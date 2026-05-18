package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadDistributionChannelPort {
    Optional<DistributionChannel> loadById(UUID id);
    List<DistributionChannel> loadAll();
}
