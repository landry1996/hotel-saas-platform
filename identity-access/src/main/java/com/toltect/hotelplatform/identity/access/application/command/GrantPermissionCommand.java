package com.toltect.hotelplatform.identity.access.application.command;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GrantPermissionCommand(
        @NotNull UUID tenantId,
        @NotNull UUID userId,
        @NotNull ProtectedModule module,
        @NotNull PermissionAction action,
        String scope,
        String grantedBy
) {}
