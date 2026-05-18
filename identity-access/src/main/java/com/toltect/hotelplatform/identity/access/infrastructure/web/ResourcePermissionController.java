package com.toltect.hotelplatform.identity.access.infrastructure.web;

import com.toltect.hotelplatform.identity.access.application.command.GrantResourcePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokeResourcePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.ResourcePermissionGrantDto;
import com.toltect.hotelplatform.identity.access.application.service.ResourcePermissionAdministrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/iam/resource-permissions")
public class ResourcePermissionController {
    private final ResourcePermissionAdministrationService service;

    public ResourcePermissionController(ResourcePermissionAdministrationService service) {
        this.service = service;
    }

    @PostMapping
    public ResourcePermissionGrantDto grant(@Valid @RequestBody GrantResourcePermissionCommand command) {
        return service.grant(command);
    }

    @DeleteMapping("/{grantId}")
    public void revoke(@PathVariable UUID grantId) {
        service.revoke(new RevokeResourcePermissionCommand(grantId));
    }

    @GetMapping
    public List<ResourcePermissionGrantDto> list(@RequestParam UUID tenantId, @RequestParam UUID userId) {
        return service.list(tenantId, userId);
    }
}
