package com.toltect.hotelplatform.platform.core.infrastructure.security;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadSupportAccessRequestPort;
import com.toltect.hotelplatform.shared.kernel.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Enforces that a PLATFORM_SUPPORT agent has an active, non-expired access grant
 * before touching any tenant-scoped data. Called explicitly from service methods
 * that are accessed via support flows.
 */
@Component
public class SupportAccessGuard {

    private final LoadSupportAccessRequestPort loadPort;

    public SupportAccessGuard(LoadSupportAccessRequestPort loadPort) {
        this.loadPort = loadPort;
    }

    /**
     * Throws UnauthorizedException if the agent has no active access on the target tenant.
     */
    public SupportAccessRequest requireActiveAccess(UUID agentUserId, UUID tenantId) {
        SupportAccessRequest grant = loadPort.findActiveByRequesterAndTenant(agentUserId, tenantId)
                .orElseThrow(() -> new UnauthorizedException(
                        "No active support access grant for tenant " + tenantId));
        if (grant.isExpired()) {
            throw new UnauthorizedException(
                    "Support access grant has expired for tenant " + tenantId);
        }
        if (!grant.isActive()) {
            throw new UnauthorizedException(
                    "Support access grant is not active for tenant " + tenantId);
        }
        return grant;
    }

    /**
     * Like requireActiveAccess but also asserts the grant is read-only (safe for READONLY scopes).
     */
    public SupportAccessRequest requireReadOnlyAccess(UUID agentUserId, UUID tenantId) {
        SupportAccessRequest grant = requireActiveAccess(agentUserId, tenantId);
        if (!grant.readOnly()) {
            throw new UnauthorizedException("Write access not permitted for this support scope");
        }
        return grant;
    }

    /**
     * Asserts write is permitted (only DATA_RESTORE_SUPPORT scope allows non-readOnly).
     */
    public SupportAccessRequest requireWriteAccess(UUID agentUserId, UUID tenantId) {
        SupportAccessRequest grant = requireActiveAccess(agentUserId, tenantId);
        if (grant.readOnly()) {
            throw new UnauthorizedException("This support access scope is read-only");
        }
        return grant;
    }
}
