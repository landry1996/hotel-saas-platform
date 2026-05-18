package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.UsageSummaryDto;
import com.toltect.hotelplatform.platform.core.domain.model.MeterKey;
import com.toltect.hotelplatform.platform.core.domain.model.TenantSubscription;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.UsageMeterJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.UsageMeterJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UsageMeteringService {

    private final UsageMeterJpaRepository usageMeterRepository;
    private final SubscriptionApplicationService subscriptionService;
    private final TenantJpaRepository tenantRepository;

    public UsageMeteringService(UsageMeterJpaRepository usageMeterRepository,
                                SubscriptionApplicationService subscriptionService,
                                TenantJpaRepository tenantRepository) {
        this.usageMeterRepository = usageMeterRepository;
        this.subscriptionService = subscriptionService;
        this.tenantRepository = tenantRepository;
    }

    public void record(UUID tenantId, MeterKey meterKey, long quantity) {
        OffsetDateTime periodStart = currentPeriodStart();
        OffsetDateTime periodEnd = currentPeriodEnd();
        int updated = usageMeterRepository.incrementQuantity(tenantId, meterKey, periodStart, quantity);
        if (updated == 0) {
            UsageMeterJpaEntity entity = new UsageMeterJpaEntity();
            entity.setId(UUID.randomUUID());
            entity.setTenantId(tenantId);
            entity.setMeterKey(meterKey);
            entity.setPeriodStart(periodStart);
            entity.setPeriodEnd(periodEnd);
            entity.setQuantity(quantity);
            usageMeterRepository.save(entity);
        }
    }

    public void recordByCode(String tenantCode, MeterKey meterKey, long quantity) {
        tenantRepository.findByCode(tenantCode)
                .ifPresent(t -> record(t.getId(), meterKey, quantity));
    }

    @Transactional(readOnly = true)
    public boolean isWithinLimit(UUID tenantId, MeterKey meterKey) {
        Optional<TenantSubscription> sub = subscriptionService.loadDomainByTenantId(tenantId);
        if (sub.isEmpty()) return false;
        long limit = sub.get().plan().limitFor(meterKey);
        if (limit == Long.MAX_VALUE) return true;
        long current = usageMeterRepository
                .findByTenantIdAndMeterKeyAndPeriodStart(tenantId, meterKey, currentPeriodStart())
                .map(UsageMeterJpaEntity::getQuantity)
                .orElse(0L);
        return current < limit;
    }

    @Transactional(readOnly = true)
    public List<UsageSummaryDto> getHistory(UUID tenantId, MeterKey meterKey) {
        long limit = subscriptionService.loadDomainByTenantId(tenantId)
                .map(s -> s.plan().limitFor(meterKey))
                .orElse(0L);
        return usageMeterRepository.findByTenantIdAndMeterKey(tenantId, meterKey).stream()
                .map(e -> {
                    long qty = e.getQuantity();
                    double pct = limit == 0 ? 100.0 : limit == Long.MAX_VALUE ? 0.0 : (qty * 100.0 / limit);
                    return new UsageSummaryDto(tenantId, e.getMeterKey().name(), qty, limit, pct,
                            e.getPeriodStart(), e.getPeriodEnd());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public UsageSummaryDto getSummary(UUID tenantId, MeterKey meterKey) {
        Optional<UsageMeterJpaEntity> entityOpt = usageMeterRepository
                .findByTenantIdAndMeterKeyAndPeriodStart(tenantId, meterKey, currentPeriodStart());
        long quantity = entityOpt.map(UsageMeterJpaEntity::getQuantity).orElse(0L);
        OffsetDateTime periodStart = entityOpt.map(UsageMeterJpaEntity::getPeriodStart).orElse(currentPeriodStart());
        OffsetDateTime periodEnd = entityOpt.map(UsageMeterJpaEntity::getPeriodEnd).orElse(currentPeriodEnd());
        String key = entityOpt.map(e -> e.getMeterKey().name()).orElse(meterKey.name());
        long limit = subscriptionService.loadDomainByTenantId(tenantId)
                .map(s -> s.plan().limitFor(meterKey))
                .orElse(0L);
        double pct = limit == 0 ? 100.0 : limit == Long.MAX_VALUE ? 0.0 : (quantity * 100.0 / limit);
        return new UsageSummaryDto(tenantId, key, quantity, limit, pct, periodStart, periodEnd);
    }

    @Transactional(readOnly = true)
    public List<UsageSummaryDto> getAllSummaries(UUID tenantId) {
        return Arrays.stream(MeterKey.values())
                .map(k -> getSummary(tenantId, k))
                .toList();
    }

    private OffsetDateTime currentPeriodStart() {
        return OffsetDateTime.now().with(TemporalAdjusters.firstDayOfMonth())
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    private OffsetDateTime currentPeriodEnd() {
        return OffsetDateTime.now().with(TemporalAdjusters.lastDayOfMonth())
                .withHour(23).withMinute(59).withSecond(59).withNano(0);
    }
}
