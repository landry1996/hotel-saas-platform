package com.toltect.hotelplatform.identity.access.infrastructure.web;

import com.toltect.hotelplatform.identity.access.application.command.RevokeAllSessionsCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokeSessionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.UserSessionDto;
import com.toltect.hotelplatform.identity.access.application.port.in.SessionManagementUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/iam/sessions")
public class SessionManagementController {
    private final SessionManagementUseCase useCase;

    public SessionManagementController(SessionManagementUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public List<UserSessionDto> list(@RequestParam UUID tenantId, @RequestParam UUID userId) { return useCase.listActive(tenantId, userId); }

    @GetMapping("/count")
    public int count(@RequestParam UUID tenantId, @RequestParam UUID userId) { return useCase.countActive(tenantId, userId); }

    @PostMapping("/revoke")
    public void revoke(@Valid @RequestBody RevokeSessionCommand command) { useCase.revoke(command); }

    @PostMapping("/revoke-all")
    public void revokeAll(@Valid @RequestBody RevokeAllSessionsCommand command) { useCase.revokeAll(command); }
}
