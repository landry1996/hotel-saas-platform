package com.toltect.hotelplatform.intelligence.domain.port.in;

import com.toltect.hotelplatform.intelligence.application.dto.GuestSegmentDto;

import java.util.UUID;

public interface SegmentGuestUseCase {
    GuestSegmentDto segment(UUID guestId);
}
