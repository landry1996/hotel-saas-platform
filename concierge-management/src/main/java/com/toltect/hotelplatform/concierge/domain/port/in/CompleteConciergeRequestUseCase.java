package com.toltect.hotelplatform.concierge.domain.port.in;

import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;

import java.util.UUID;

public interface CompleteConciergeRequestUseCase {
    ConciergeRequestDto complete(UUID requestId, String resolution);
    ConciergeRequestDto cancel(UUID requestId);
}
