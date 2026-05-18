package com.toltect.hotelplatform.loyalty.domain.port.out;

import com.toltect.hotelplatform.loyalty.domain.model.LoyaltyAccount;

public interface SaveLoyaltyAccountPort {
    LoyaltyAccount save(LoyaltyAccount account);
}
