package com.toltect.hotelplatform.identity.infrastructure.persistence;

import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;
import com.toltect.hotelplatform.identity.domain.port.out.LoadPlatformUserAccountPort;
import com.toltect.hotelplatform.identity.domain.port.out.LoadUserTenantRolesPort;
import com.toltect.hotelplatform.platform.core.domain.model.PlatformRole;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantMembershipJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PlatformAuthenticationAdapter implements LoadPlatformUserAccountPort, LoadUserTenantRolesPort {

    private final PlatformUserJpaRepository platformUserJpaRepository;
    private final TenantMembershipJpaRepository tenantMembershipJpaRepository;

    public PlatformAuthenticationAdapter(PlatformUserJpaRepository platformUserJpaRepository,
                                         TenantMembershipJpaRepository tenantMembershipJpaRepository) {
        this.platformUserJpaRepository = platformUserJpaRepository;
        this.tenantMembershipJpaRepository = tenantMembershipJpaRepository;
    }

    @Override
    public Optional<PlatformUserAccount> loadByEmail(String email) {
        return platformUserJpaRepository.findByEmailIgnoreCase(email)
                .map(this::toDomain);
    }

    @Override
    public List<String> loadRoleCodes(UUID userId, String tenantCode) {
        return tenantMembershipJpaRepository.findByPlatformUser_IdAndTenant_CodeIgnoreCase(userId, tenantCode).stream()
                .map(TenantMembershipJpaEntity::getRoleCode)
                .toList();
    }

    @Override
    public List<String> loadPlatformRoles(UUID userId) {
        return tenantMembershipJpaRepository.findByPlatformUser_Id(userId).stream()
                .map(TenantMembershipJpaEntity::getRoleCode)
                .filter(code -> {
                    try { return PlatformRole.valueOf(code).isPlatformLevel(); }
                    catch (IllegalArgumentException e) { return false; }
                })
                .distinct()
                .toList();
    }

    private PlatformUserAccount toDomain(PlatformUserJpaEntity entity) {
        return new PlatformUserAccount(entity.getId(), entity.getEmail(), entity.getPasswordHash(), entity.getStatus());
    }
}
