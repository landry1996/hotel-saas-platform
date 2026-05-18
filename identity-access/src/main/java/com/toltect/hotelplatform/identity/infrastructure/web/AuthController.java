package com.toltect.hotelplatform.identity.infrastructure.web;

import com.toltect.hotelplatform.identity.application.command.PlatformLoginCommand;
import com.toltect.hotelplatform.identity.application.dto.AuthTokenResponse;
import com.toltect.hotelplatform.identity.application.port.in.PlatformLoginUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/platform/auth")
public class AuthController {

    private final PlatformLoginUseCase platformLoginUseCase;

    public AuthController(PlatformLoginUseCase platformLoginUseCase) {
        this.platformLoginUseCase = platformLoginUseCase;
    }

    @PostMapping("/token")
    public ResponseEntity<AuthTokenResponse> login(@Valid @RequestBody PlatformLoginRequest request) {
        return ResponseEntity.ok(platformLoginUseCase.login(
                new PlatformLoginCommand(request.email(), request.password(), request.tenantCode())
        ));
    }
}
