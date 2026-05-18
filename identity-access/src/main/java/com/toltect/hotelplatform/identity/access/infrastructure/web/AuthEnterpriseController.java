package com.toltect.hotelplatform.identity.access.infrastructure.web;

import com.toltect.hotelplatform.identity.access.application.command.*;
import com.toltect.hotelplatform.identity.access.application.dto.*;
import com.toltect.hotelplatform.identity.access.domain.port.in.AuthorizationUseCase;
import com.toltect.hotelplatform.identity.access.domain.port.in.EnterpriseAuthenticationUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/platform/iam")
public class AuthEnterpriseController {
    private final EnterpriseAuthenticationUseCase authenticationUseCase;
    private final AuthorizationUseCase authorizationUseCase;

    public AuthEnterpriseController(EnterpriseAuthenticationUseCase authenticationUseCase, AuthorizationUseCase authorizationUseCase) {
        this.authenticationUseCase = authenticationUseCase;
        this.authorizationUseCase = authorizationUseCase;
    }

    @PostMapping("/login")
    public AuthTokensDto login(@Valid @RequestBody LoginCommand command) { return authenticationUseCase.login(command); }

    @PostMapping("/refresh")
    public AuthTokensDto refresh(@Valid @RequestBody RefreshAccessTokenCommand command) { return authenticationUseCase.refresh(command); }

    @PostMapping("/revoke")
    public void revoke(@Valid @RequestBody RevokeRefreshTokenCommand command) { authenticationUseCase.revoke(command); }

    @PostMapping("/mfa/totp/start")
    public TotpEnrollmentQrDto start(@RequestBody StartTotpEnrollmentCommand command) { return authenticationUseCase.startTotpEnrollment(command); }

    @PostMapping("/mfa/totp/confirm")
    public TotpEnrollmentDto confirm(@RequestBody ConfirmTotpEnrollmentCommand command) { return authenticationUseCase.confirmTotpEnrollment(command); }

    @PostMapping("/authorize")
    public AccessDecisionDto authorize(@RequestBody EvaluateAccessCommand command) { return authorizationUseCase.evaluate(command); }
}
