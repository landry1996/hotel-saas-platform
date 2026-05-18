package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;

public interface SaveResourcePermissionGrantPort {
    ResourcePermissionGrant save(ResourcePermissionGrant grant);
}
