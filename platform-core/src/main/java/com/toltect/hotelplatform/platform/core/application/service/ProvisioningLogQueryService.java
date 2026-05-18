package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.ProvisioningLogDto;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.ProvisioningLogJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.ProvisioningLogJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProvisioningLogQueryService {

    private final ProvisioningLogJpaRepository repository;

    public ProvisioningLogQueryService(ProvisioningLogJpaRepository repository) {
        this.repository = repository;
    }

    public List<ProvisioningLogDto> findByTenant(UUID tenantId) {
        return repository.findByTenant_IdOrderByExecutedAtDesc(tenantId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ProvisioningLogDto toDto(ProvisioningLogJpaEntity e) {
        return new ProvisioningLogDto(
                e.getId(),
                e.getTenant().getId(),
                e.getTenant().getCode(),
                e.getOperationType(),
                e.getStatus(),
                e.getExecutedAt(),
                e.getDetailsJson()
        );
    }
}
