package com.toltect.hotelplatform.concierge.domain.port.in;

import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;

import java.util.UUID;

public interface AssignConciergeRequestUseCase {
    ConciergeRequestDto assign(UUID requestId, UUID staffId);
}
