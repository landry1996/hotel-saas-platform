package com.toltect.hotelplatform.platform.core.infrastructure.persistence;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SaveSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.SupportAccessRequestJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.SupportAccessRequestJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SupportAccessPersistenceAdapter implements SaveSupportAccessRequestPort, LoadSupportAccessRequestPort {

    private final SupportAccessRequestJpaRepository repository;
    private final TenantJpaRepository tenantRepository;

    public SupportAccessPersistenceAdapter(SupportAccessRequestJpaRepository repository,
                                           TenantJpaRepository tenantRepository) {
        this.repository = repository;
        this.tenantRepository = tenantRepository;
    }

    @Override
    public SupportAccessRequest save(SupportAccessRequest domain) {
        SupportAccessRequestJpaEntity entity = toEntity(domain);
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<SupportAccessRequest> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SupportAccessRequest> findByRequesterUserId(UUID requesterUserId) {
        return repository.findByRequesterUserId(requesterUserId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SupportAccessRequest> findByTenantId(UUID tenantId) {
        return repository.findByTenant_Id(tenantId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SupportAccessRequest> findByStatus(SupportAccessStatus status) {
        return repository.findByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<SupportAccessRequest> findActiveByRequesterAndTenant(UUID requesterUserId, UUID tenantId) {
        return repository.findActiveByRequesterAndTenant(requesterUserId, tenantId).map(this::toDomain);
    }

    private SupportAccessRequestJpaEntity toEntity(SupportAccessRequest d) {
        SupportAccessRequestJpaEntity e = new SupportAccessRequestJpaEntity();
        e.setId(d.id());
        e.setRequesterUserId(d.requesterUserId());
        TenantJpaEntity tenant = tenantRepository.getReferenceById(d.tenantId());
        e.setTenant(tenant);
        e.setScope(d.scope());
        e.setJustification(d.justification());
        e.setStatus(d.status());
        e.setReadOnly(d.readOnly());
        e.setSensitiveDataAllowed(d.sensitiveDataAllowed());
        e.setApprovedByUserId(d.approvedByUserId());
        e.setRejectedByUserId(d.rejectedByUserId());
        e.setExpiresAt(d.expiresAt() != null ? d.expiresAt().atOffset(ZoneOffset.UTC) : null);
        e.setRevokedAt(d.revokedAt() != null ? d.revokedAt().atOffset(ZoneOffset.UTC) : null);
        e.setRevokedByUserId(d.revokedByUserId());
        e.setReviewerNote(d.reviewerNote());
        return e;
    }

    private SupportAccessRequest toDomain(SupportAccessRequestJpaEntity e) {
        return new SupportAccessRequest(
                e.getId(),
                e.getRequesterUserId(),
                e.getTenant().getId(),
                e.getScope(),
                e.getJustification(),
                e.getStatus(),
                e.isReadOnly(),
                e.isSensitiveDataAllowed(),
                e.getApprovedByUserId(),
                e.getRejectedByUserId(),
                toInstant(e.getExpiresAt()),
                toInstant(e.getRevokedAt()),
                e.getRevokedByUserId(),
                e.getReviewerNote(),
                e.getCreatedAt() != null ? e.getCreatedAt().toInstant() : null,
                e.getUpdatedAt() != null ? e.getUpdatedAt().toInstant() : null
        );
    }

    private java.time.Instant toInstant(OffsetDateTime odt) {
        return odt != null ? odt.toInstant() : null;
    }
}
