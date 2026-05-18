package com.toltect.hotelplatform.concierge.domain.port.in;

import com.toltect.hotelplatform.concierge.application.command.CreateConciergeRequestCommand;
import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;

public interface CreateConciergeRequestUseCase {
    ConciergeRequestDto createRequest(CreateConciergeRequestCommand command);
}
