package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseApprovalBridge;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodCloseApprovalBridgePort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodCloseApprovalBridgePort;
import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.AccountingPeriodCloseApprovalBridgeJpaEntity;
import com.toltect.hotelplatform.finance.infrastructure.persistence.repository.AccountingPeriodCloseApprovalBridgeJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccountingPeriodCloseApprovalBridgeJpaAdapter implements LoadAccountingPeriodCloseApprovalBridgePort, SaveAccountingPeriodCloseApprovalBridgePort {
    private final AccountingPeriodCloseApprovalBridgeJpaRepository repository;

    public AccountingPeriodCloseApprovalBridgeJpaAdapter(AccountingPeriodCloseApprovalBridgeJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<AccountingPeriodCloseApprovalBridge> loadByCloseJobId(UUID closeJobId) {
        return repository.findByCloseJobId(closeJobId).map(this::toDomain);
    }

    @Override
    public AccountingPeriodCloseApprovalBridge save(AccountingPeriodCloseApprovalBridge bridge) {
        AccountingPeriodCloseApprovalBridgeJpaEntity entity = new AccountingPeriodCloseApprovalBridgeJpaEntity();
        entity.setId(bridge.id()); entity.setCloseJobId(bridge.closeJobId()); entity.setApprovalRequestId(bridge.approvalRequestId()); entity.setCreatedAt(bridge.createdAt());
        entity.setVersion(bridge.version());
        return toDomain(repository.save(entity));
    }

    private AccountingPeriodCloseApprovalBridge toDomain(AccountingPeriodCloseApprovalBridgeJpaEntity entity) {
        return new AccountingPeriodCloseApprovalBridge(entity.getId(), entity.getCloseJobId(), entity.getApprovalRequestId(), entity.getCreatedAt(), entity.getVersion());
    }
}
