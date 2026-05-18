package com.toltect.hotelplatform.concierge.domain.port.in;

import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConciergeQueryUseCase {
    Optional<ConciergeRequestDto> findById(UUID id);
    List<ConciergeRequestDto> listAll();
}
