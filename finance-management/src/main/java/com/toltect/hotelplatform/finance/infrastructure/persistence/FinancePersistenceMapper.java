package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.finance.domain.model.*;
import com.toltect.hotelplatform.finance.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

@Component
public class FinancePersistenceMapper {
    public GeneralLedgerAccountJpaEntity toEntity(GeneralLedgerAccount account) {
        GeneralLedgerAccountJpaEntity entity = new GeneralLedgerAccountJpaEntity();
        entity.setId(account.id()); entity.setCode(account.code()); entity.setName(account.name()); entity.setType(account.type());
        entity.setReconcilable(account.reconcilable()); entity.setActive(account.active()); entity.setCreatedAt(account.createdAt()); entity.setUpdatedAt(account.updatedAt());
        return entity;
    }
    public GeneralLedgerAccount toDomain(GeneralLedgerAccountJpaEntity entity) {
        return new GeneralLedgerAccount(entity.getId(), entity.getCode(), entity.getName(), entity.getType(), entity.isReconcilable(), entity.isActive(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
    public AccountingPeriodJpaEntity toEntity(AccountingPeriod period) {
        AccountingPeriodJpaEntity entity = new AccountingPeriodJpaEntity();
        entity.setId(period.id()); entity.setCode(period.code()); entity.setStartDate(period.startDate()); entity.setEndDate(period.endDate()); entity.setStatus(period.status()); entity.setCreatedAt(period.createdAt()); entity.setUpdatedAt(period.updatedAt());
        return entity;
    }
    public AccountingPeriod toDomain(AccountingPeriodJpaEntity entity) {
        return new AccountingPeriod(entity.getId(), entity.getCode(), entity.getStartDate(), entity.getEndDate(), entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
