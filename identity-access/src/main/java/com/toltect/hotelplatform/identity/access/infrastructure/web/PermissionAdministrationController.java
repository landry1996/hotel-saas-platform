package com.toltect.hotelplatform.identity.access.infrastructure.web;

import com.toltect.hotelplatform.identity.access.application.command.BulkGrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.GrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.PermissionGrantDto;
import com.toltect.hotelplatform.identity.access.application.port.in.PermissionAdministrationUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/iam/permissions")
public class PermissionAdministrationController {
    private final PermissionAdministrationUseCase useCase;

    public PermissionAdministrationController(PermissionAdministrationUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public PermissionGrantDto grant(@Valid @RequestBody GrantPermissionCommand command) { return useCase.grant(command); }

    @PostMapping("/bulk")
    public List<PermissionGrantDto> grantAll(@Valid @RequestBody BulkGrantPermissionCommand command) { return useCase.grantAll(command); }

    @DeleteMapping
    public void revoke(@Valid @RequestBody RevokePermissionCommand command) { useCase.revoke(command); }

    @GetMapping
    public List<PermissionGrantDto> list(@RequestParam UUID tenantId, @RequestParam UUID userId) { return useCase.list(tenantId, userId); }
}
