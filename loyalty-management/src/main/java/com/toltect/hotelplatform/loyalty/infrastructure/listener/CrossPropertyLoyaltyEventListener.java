package com.toltect.hotelplatform.loyalty.infrastructure.listener;

import com.toltect.hotelplatform.property.domain.event.CrossPropertyLoyaltyPointsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class CrossPropertyLoyaltyEventListener {

    private static final Logger log = LoggerFactory.getLogger(CrossPropertyLoyaltyEventListener.class);

    @Async
    @EventListener
    public void onCrossPropertyPoints(CrossPropertyLoyaltyPointsEvent event) {
        log.info("[LOYALTY][CROSS-PROPERTY] group={} source={} guest={} delta={} multiplier={} ref={}",
                event.groupId(), event.sourcePropertyId(), event.guestId(),
                event.pointsDelta(), event.earnMultiplier(), event.referenceId());
        // Downstream: apply earn_multiplier, propagate balance change to sibling properties
        // Full implementation wires EarnPointsUseCase per sibling tenant via TenantContextHolder
    }
}
