package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.command.TriggerInventorySyncCommand;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;

public interface InventorySyncUseCase {
    SyncResultDto syncInventory(TriggerInventorySyncCommand command);
}
