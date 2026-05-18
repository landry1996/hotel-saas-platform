package com.toltect.hotelplatform.identity.access.application.port.in;

import com.toltect.hotelplatform.identity.access.application.command.BulkGrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.GrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.PermissionGrantDto;

import java.util.List;
import java.util.UUID;

public interface PermissionAdministrationUseCase {
    PermissionGrantDto grant(GrantPermissionCommand command);
    List<PermissionGrantDto> grantAll(BulkGrantPermissionCommand command);
    void revoke(RevokePermissionCommand command);
    List<PermissionGrantDto> list(UUID tenantId, UUID userId);
}
