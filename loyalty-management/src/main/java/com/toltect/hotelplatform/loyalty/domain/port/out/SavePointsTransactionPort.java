package com.toltect.hotelplatform.loyalty.domain.port.out;

import com.toltect.hotelplatform.loyalty.domain.model.PointsTransaction;

public interface SavePointsTransactionPort {
    PointsTransaction save(PointsTransaction transaction);
}
