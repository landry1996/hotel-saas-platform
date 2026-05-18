package com.toltect.hotelplatform.identity.access;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;
import com.toltect.hotelplatform.identity.access.infrastructure.config.IdentityEnterpriseConfiguration;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = IdentityEnterpriseConfiguration.class)
class IdentityAccessMultiTenantSpringBootTest {

    @Autowired
    private AccessPolicyStrategy accessPolicyStrategy;

    @AfterEach
    void cleanup() {
        TenantContextHolder.clear();
    }

    @Test
    void shouldEvaluateAccessWithinTenantContext() {
        TenantContextHolder.set(new TenantContext(
                "royal-palm", "htl_royal_palm", TenantSource.DEFAULT));

        PermissionContext context = new PermissionContext(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Set.of("MANAGER"),
                Set.of("FINANCE:CLOSE"),
                "FINANCE",
                true,
                "FINANCE_PERIOD",
                "APPROVE"
        );

        assertTrue(accessPolicyStrategy.evaluate(context).granted());
        assertEquals("royal-palm", TenantContextHolder.getTenantCode());
    }
}
