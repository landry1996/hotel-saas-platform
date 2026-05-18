package com.toltect.hotelplatform.identity.application.port.in;

import com.toltect.hotelplatform.identity.application.command.PlatformLoginCommand;
import com.toltect.hotelplatform.identity.application.dto.AuthTokenResponse;

public interface PlatformLoginUseCase {

    AuthTokenResponse login(PlatformLoginCommand command);
}
