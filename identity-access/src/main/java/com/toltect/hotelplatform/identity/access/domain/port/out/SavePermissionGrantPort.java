package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;

import java.util.List;

public interface SavePermissionGrantPort {
    PermissionGrant save(PermissionGrant grant);
    void disableByBusinessKey(String tenantId, String userId, String module, String action);
    List<PermissionGrant> saveAll(List<PermissionGrant> grants);
}
