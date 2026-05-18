package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BulkGrantPermissionCommand(
        @NotEmpty @Valid List<GrantPermissionCommand> grants
) {}
