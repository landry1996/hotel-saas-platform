package com.toltect.hotelplatform.loyalty.domain.port.out;

import com.toltect.hotelplatform.loyalty.domain.model.PointsTransaction;

import java.util.List;
import java.util.UUID;

public interface LoadPointsTransactionPort {
    List<PointsTransaction> loadByAccountId(UUID accountId);
}
