package com.toltect.hotelplatform.loyalty.domain.port.in;

import com.toltect.hotelplatform.loyalty.application.dto.LoyaltyAccountDto;
import com.toltect.hotelplatform.loyalty.application.dto.PointsTransactionDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoyaltyQueryUseCase {
    Optional<LoyaltyAccountDto> findById(UUID accountId);
    Optional<LoyaltyAccountDto> findByGuestId(UUID guestId);
    List<PointsTransactionDto> listTransactions(UUID accountId);
}
