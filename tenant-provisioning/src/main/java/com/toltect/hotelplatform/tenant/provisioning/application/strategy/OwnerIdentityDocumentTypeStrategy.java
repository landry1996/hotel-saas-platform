package com.toltect.hotelplatform.tenant.provisioning.application.strategy;

import com.toltect.hotelplatform.platform.core.domain.model.IdentityDocumentType;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;

public interface OwnerIdentityDocumentTypeStrategy {

    IdentityDocumentType resolve(ProvisionTenantRequest request);
}
