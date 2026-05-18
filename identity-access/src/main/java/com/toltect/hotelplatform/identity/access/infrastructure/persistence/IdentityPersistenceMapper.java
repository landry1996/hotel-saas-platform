package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.*;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

@Component
public class IdentityPersistenceMapper {
    public RefreshToken toDomain(RefreshTokenJpaEntity entity) {
        return new RefreshToken(entity.getId(), entity.getUserId(), entity.getTenantId(), entity.getTokenHash(),
                entity.getFamilyId(), entity.getParentTokenId(), RefreshTokenStatus.valueOf(entity.getStatus()),
                entity.getIssuedAt(), entity.getExpiresAt(), entity.getRevokedAt(), entity.getRevokeReason());
    }
    public RefreshTokenJpaEntity toEntity(RefreshToken domain) {
        RefreshTokenJpaEntity entity = new RefreshTokenJpaEntity();
        entity.setId(domain.id()); entity.setUserId(domain.userId()); entity.setTenantId(domain.tenantId());
        entity.setTokenHash(domain.tokenHash()); entity.setFamilyId(domain.familyId()); entity.setParentTokenId(domain.parentTokenId());
        entity.setStatus(domain.status().name()); entity.setIssuedAt(domain.issuedAt()); entity.setExpiresAt(domain.expiresAt());
        entity.setRevokedAt(domain.revokedAt()); entity.setRevokeReason(domain.revokeReason());
        return entity;
    }
    public MfaEnrollment toDomain(MfaEnrollmentJpaEntity entity) {
        return new MfaEnrollment(entity.getId(), entity.getUserId(), MfaMethod.valueOf(entity.getMethod()), entity.getSecret(), entity.isVerified(), entity.getEnrolledAt(), entity.getVerifiedAt());
    }
    public MfaEnrollmentJpaEntity toEntity(MfaEnrollment domain) {
        MfaEnrollmentJpaEntity entity = new MfaEnrollmentJpaEntity();
        entity.setId(domain.id()); entity.setUserId(domain.userId()); entity.setMethod(domain.method().name());
        entity.setSecret(domain.secret()); entity.setVerified(domain.verified()); entity.setEnrolledAt(domain.enrolledAt()); entity.setVerifiedAt(domain.verifiedAt());
        return entity;
    }
}
