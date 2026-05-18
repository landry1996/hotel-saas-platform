package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseApprovalBridge;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.AccountingPeriodCloseApprovalBridgeJpaRepository;
import com.toltect.hotelplatform.technical.testing.AbstractPostgresContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import(AccountingPeriodCloseApprovalBridgeJpaAdapter.class)
class AccountingPeriodCloseApprovalBridgeJpaAdapterIT extends AbstractPostgresContainerTest {

    @Autowired
    private AccountingPeriodCloseApprovalBridgeJpaAdapter adapter;

    @Autowired
    private AccountingPeriodCloseApprovalBridgeJpaRepository repository;

    @Test
    void shouldPersistAndReloadBridgeByCloseJobId() {
        AccountingPeriodCloseApprovalBridge bridge = new AccountingPeriodCloseApprovalBridge(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now(), null);
        adapter.save(bridge);
        assertTrue(adapter.loadByCloseJobId(bridge.closeJobId()).isPresent());
        assertTrue(repository.findByCloseJobId(bridge.closeJobId()).isPresent());
    }
}
