package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.command.TriggerRateSyncCommand;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;

public interface RateSyncUseCase {
    SyncResultDto syncRates(TriggerRateSyncCommand command);
}
