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
public class CreateMembershipStep implements TenantProvisioningStep {
    private final TenantMembershipJpaRepository tenantMembershipJpaRepository;
    public CreateMembershipStep(TenantMembershipJpaRepository tenantMembershipJpaRepository) { this.tenantMembershipJpaRepository = tenantMembershipJpaRepository; }
    @Override public int order() { return 40; }

    @Override
    public void execute(ProvisioningContext context) {
        TenantMembershipJpaEntity membership = new TenantMembershipJpaEntity();
        membership.setId(UUID.randomUUID());
        membership.setTenant(context.tenant());
        membership.setPlatformUser(context.owner());
        membership.setRoleCode("OWNER");
        membership.setOwner(true);
        membership.setDefaultMembership(true);
        membership.setStatus(UserStatus.ACTIVE);
        context.membership(tenantMembershipJpaRepository.save(membership));
    }

    @Override
    public void compensate(ProvisioningContext context) {
        if (context.membership() != null) tenantMembershipJpaRepository.delete(context.membership());
    }
}
