package com.toltect.hotelplatform.identity.access.domain.port.in;

import com.toltect.hotelplatform.identity.access.application.command.*;
import com.toltect.hotelplatform.identity.access.application.dto.*;

public interface EnterpriseAuthenticationUseCase {
    AuthTokensDto login(LoginCommand command);
    AuthTokensDto refresh(RefreshAccessTokenCommand command);
    void revoke(RevokeRefreshTokenCommand command);
    TotpEnrollmentQrDto startTotpEnrollment(StartTotpEnrollmentCommand command);
    TotpEnrollmentDto confirmTotpEnrollment(ConfirmTotpEnrollmentCommand command);
}
