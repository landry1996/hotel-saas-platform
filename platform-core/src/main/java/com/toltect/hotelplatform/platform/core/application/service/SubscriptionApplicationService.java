package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.TenantSubscriptionDto;
import com.toltect.hotelplatform.platform.core.domain.model.SaasPlan;
import com.toltect.hotelplatform.platform.core.domain.model.SubscriptionStatus;
import com.toltect.hotelplatform.platform.core.domain.model.TenantSubscription;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantSubscriptionJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantSubscriptionJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class SubscriptionApplicationService {

    private final TenantSubscriptionJpaRepository repository;

    public SubscriptionApplicationService(TenantSubscriptionJpaRepository repository) {
        this.repository = repository;
    }

    public TenantSubscriptionDto createTrialSubscription(UUID tenantId, SaasPlan plan) {
        OffsetDateTime now = OffsetDateTime.now();
        TenantSubscriptionJpaEntity entity = new TenantSubscriptionJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setTenantId(tenantId);
        entity.setPlanCode(plan);
        entity.setStatus(SubscriptionStatus.TRIAL);
        entity.setTrialEndsAt(now.plusDays(14));
        entity.setCurrentPeriodStart(now);
        entity.setCurrentPeriodEnd(now.plusMonths(1));
        return toDto(repository.save(entity));
    }

    public TenantSubscriptionDto upgradePlan(UUID tenantId, SaasPlan newPlan) {
        TenantSubscriptionJpaEntity entity = repository.findByTenantId(tenantId)
                .orElseThrow(() -> new NotFoundException("Subscription not found for tenant: " + tenantId));
        entity.setPlanCode(newPlan);
        entity.setStatus(SubscriptionStatus.ACTIVE);
        return toDto(repository.save(entity));
    }

    public TenantSubscriptionDto activate(UUID tenantId) {
        TenantSubscriptionJpaEntity entity = repository.findByTenantId(tenantId)
                .orElseThrow(() -> new NotFoundException("Subscription not found for tenant: " + tenantId));
        entity.setStatus(SubscriptionStatus.ACTIVE);
        return toDto(repository.save(entity));
    }

    public TenantSubscriptionDto cancel(UUID tenantId) {
        TenantSubscriptionJpaEntity entity = repository.findByTenantId(tenantId)
                .orElseThrow(() -> new NotFoundException("Subscription not found for tenant: " + tenantId));
        entity.setStatus(SubscriptionStatus.CANCELLED);
        return toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Optional<TenantSubscriptionDto> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TenantSubscription> loadDomainByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).map(this::toDomain);
    }

    private TenantSubscriptionDto toDto(TenantSubscriptionJpaEntity e) {
        return TenantSubscriptionDto.from(toDomain(e));
    }

    private TenantSubscription toDomain(TenantSubscriptionJpaEntity e) {
        return new TenantSubscription(
                e.getId(), e.getTenantId(), e.getPlanCode(), e.getStatus(),
                e.getTrialEndsAt(), e.getCurrentPeriodStart(), e.getCurrentPeriodEnd(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
