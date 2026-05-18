package com.toltect.hotelplatform.intelligence.domain.port.out;

import com.toltect.hotelplatform.intelligence.domain.model.GuestSegment;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadGuestSegmentPort {
    Optional<GuestSegment> loadByGuestId(UUID guestId);
    List<GuestSegment> loadBySegment(SegmentType segment);
    List<GuestSegment> loadAll();
}
