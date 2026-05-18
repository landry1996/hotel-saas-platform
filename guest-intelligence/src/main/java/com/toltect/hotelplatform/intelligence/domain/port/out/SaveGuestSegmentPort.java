package com.toltect.hotelplatform.intelligence.domain.port.out;

import com.toltect.hotelplatform.intelligence.domain.model.GuestSegment;

public interface SaveGuestSegmentPort {
    GuestSegment save(GuestSegment segment);
}
