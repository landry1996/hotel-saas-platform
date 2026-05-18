package com.toltect.hotelplatform.loyalty.domain.port.out;

import com.toltect.hotelplatform.loyalty.domain.model.LoyaltyAccount;

import java.util.Optional;
import java.util.UUID;

public interface LoadLoyaltyAccountPort {
    Optional<LoyaltyAccount> loadById(UUID id);
    Optional<LoyaltyAccount> loadByGuestId(UUID guestId);
}
