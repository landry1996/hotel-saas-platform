package com.toltect.hotelplatform.tenant.provisioning.application.strategy;

import com.toltect.hotelplatform.platform.core.domain.model.IdentityDocumentType;
import com.toltect.hotelplatform.tenant.provisioning.domain.model.ProvisionTenantRequest;
import org.springframework.stereotype.Component;

@Component
public class CountryAwareOwnerIdentityDocumentTypeStrategy implements OwnerIdentityDocumentTypeStrategy {

    @Override
    public IdentityDocumentType resolve(ProvisionTenantRequest request) {
        return request.countryCode().equalsIgnoreCase(request.ownerNationalityCode())
                ? IdentityDocumentType.CNI
                : IdentityDocumentType.PASSPORT;
    }
}
