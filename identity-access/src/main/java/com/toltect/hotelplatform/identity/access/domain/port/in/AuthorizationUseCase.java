package com.toltect.hotelplatform.identity.access.domain.port.in;

import com.toltect.hotelplatform.identity.access.application.command.EvaluateAccessCommand;
import com.toltect.hotelplatform.identity.access.application.dto.AccessDecisionDto;

public interface AuthorizationUseCase {
    AccessDecisionDto evaluate(EvaluateAccessCommand command);
}
