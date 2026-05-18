package com.toltect.hotelplatform.intelligence.domain.port.in;

import com.toltect.hotelplatform.intelligence.application.dto.GuestSegmentDto;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetGuestSegmentUseCase {
    Optional<GuestSegmentDto> findByGuestId(UUID guestId);
    List<GuestSegmentDto> listBySegment(SegmentType segmentType);
    List<GuestSegmentDto> listAll();
}
