package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.ResourcePermissionGrantJpaRepository;
import com.toltect.hotelplatform.technical.testing.AbstractPostgresContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(ResourcePermissionGrantJpaAdapter.class)
class ResourcePermissionGrantJpaAdapterIT extends AbstractPostgresContainerTest {

    @Autowired
    private ResourcePermissionGrantJpaAdapter adapter;

    @Autowired
    private ResourcePermissionGrantJpaRepository repository;

    @Autowired(required = false)
    private TestEntityManager testEntityManager;

    @Test
    void shouldPersistAndReloadActiveResourceGrant() {
        ResourcePermissionGrant grant = new ResourcePermissionGrant(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                ProtectedModule.FINANCE, PermissionAction.APPROVE,
                "ACCOUNTING_PERIOD", "2026-04", true, Instant.now(), UUID.randomUUID());
        adapter.save(grant);
        assertEquals(1, adapter.loadActiveByTenantAndUser(grant.tenantId(), grant.userId()).size());
        assertEquals(1, repository.count());
    }
}
