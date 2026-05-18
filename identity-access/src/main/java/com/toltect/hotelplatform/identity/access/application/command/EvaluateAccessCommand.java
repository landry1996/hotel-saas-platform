package com.toltect.hotelplatform.identity.access.application.command;

import java.util.Set;
import java.util.UUID;

public record EvaluateAccessCommand(
        UUID userId,
        UUID tenantId,
        Set<String> roleCodes,
        Set<String> permissions,
        String department,
        boolean owner,
        String resource,
        String action
) {
}
