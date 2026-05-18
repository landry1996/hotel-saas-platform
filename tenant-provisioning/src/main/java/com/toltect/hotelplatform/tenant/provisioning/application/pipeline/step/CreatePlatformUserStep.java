package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.platform.core.domain.model.*;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.*;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.*;
import com.toltect.hotelplatform.identity.domain.port.out.HashPasswordPort;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import com.toltect.hotelplatform.tenant.provisioning.application.strategy.OwnerIdentityDocumentTypeStrategy;
import com.toltect.hotelplatform.tenant.provisioning.application.strategy.SchemaNameStrategy;
import com.toltect.hotelplatform.tenant.provisioning.infrastructure.flyway.TenantSchemaMigrationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Component
public class CreatePlatformUserStep implements TenantProvisioningStep {
    private final PlatformUserJpaRepository platformUserJpaRepository;
    private final HashPasswordPort hashPasswordPort;
    private final OwnerIdentityDocumentTypeStrategy ownerIdentityDocumentTypeStrategy;

    public CreatePlatformUserStep(PlatformUserJpaRepository platformUserJpaRepository, HashPasswordPort hashPasswordPort, OwnerIdentityDocumentTypeStrategy ownerIdentityDocumentTypeStrategy) {
        this.platformUserJpaRepository = platformUserJpaRepository;
        this.hashPasswordPort = hashPasswordPort;
        this.ownerIdentityDocumentTypeStrategy = ownerIdentityDocumentTypeStrategy;
    }

    @Override public int order() { return 20; }

    @Override
    public void execute(ProvisioningContext context) {
        PlatformUserJpaEntity owner = platformUserJpaRepository.findByEmailIgnoreCase(context.request().ownerEmail()).orElseGet(() -> {
            PlatformUserJpaEntity entity = new PlatformUserJpaEntity();
            entity.setId(UUID.randomUUID());
            entity.setFirstName(context.request().ownerFirstName());
            entity.setLastName(context.request().ownerLastName());
            entity.setEmail(context.request().ownerEmail().toLowerCase(Locale.ROOT));
            entity.setPhoneNumber(context.request().ownerPhoneNumber());
            entity.setPasswordHash(hashPasswordPort.hash(context.request().ownerRawPassword()));
            entity.setIdentityDocumentType(ownerIdentityDocumentTypeStrategy.resolve(context.request()));
            entity.setIdentityDocumentNumber(context.request().ownerIdentityDocumentNumber());
            entity.setNationalityCode(context.request().ownerNationalityCode().toUpperCase(Locale.ROOT));
            entity.setGender(context.request().ownerGender());
            entity.setProfessionalActivity(context.request().ownerProfessionalActivity());
            entity.setStatus(UserStatus.ACTIVE);
            entity.setMfaEnabled(false);
            return platformUserJpaRepository.save(entity);
        });
        context.owner(owner);
    }
}
