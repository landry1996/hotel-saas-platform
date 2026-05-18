package com.toltect.hotelplatform.distribution.infrastructure.listener;

import com.toltect.hotelplatform.property.domain.event.CrossPropertyInventorySignalEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class CrossPropertyInventoryEventListener {

    private static final Logger log = LoggerFactory.getLogger(CrossPropertyInventoryEventListener.class);

    @Async
    @EventListener
    public void onInventorySignal(CrossPropertyInventorySignalEvent event) {
        log.info("[DISTRIBUTION][CROSS-PROPERTY] group={} source={} roomType={} remaining={} date={}",
                event.groupId(), event.sourcePropertyId(), event.roomTypeCode(),
                event.remainingAllotment(), event.stayDate());
        // Downstream: query property_inventory_share for this source property,
        // trigger InventorySyncUseCase on target properties when allotment falls below threshold
    }
}
