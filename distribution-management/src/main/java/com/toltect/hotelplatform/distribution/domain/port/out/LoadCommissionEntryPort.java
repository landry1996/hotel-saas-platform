package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.CommissionEntry;

import java.util.List;
import java.util.UUID;

public interface LoadCommissionEntryPort {
    List<CommissionEntry> loadByChannelId(UUID channelId);
}
