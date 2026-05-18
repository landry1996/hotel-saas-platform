package com.toltect.hotelplatform.identity.access.application.command;

import java.util.UUID;

public record RevokeResourcePermissionCommand(UUID grantId) {}
