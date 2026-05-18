package com.toltect.hotelplatform.concierge.domain.port.out;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequest;

public interface SaveConciergeRequestPort {
    ConciergeRequest save(ConciergeRequest request);
}
