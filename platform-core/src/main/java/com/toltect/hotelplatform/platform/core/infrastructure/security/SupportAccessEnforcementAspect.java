package com.toltect.hotelplatform.platform.core.infrastructure.security;

import com.toltect.hotelplatform.technical.security.jwt.JwtPrincipal;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.util.UUID;

/**
 * Automatically enforces {@link RequiresSupportAccess} on any annotated method.
 * Resolves {@code tenantId} from the method parameters by name and the caller's
 * userId from the JWT principal in the SecurityContext.
 */
@Aspect
@Component
public class SupportAccessEnforcementAspect {

    private final SupportAccessGuard guard;

    public SupportAccessEnforcementAspect(SupportAccessGuard guard) {
        this.guard = guard;
    }

    @Before("@annotation(requiresSupportAccess)")
    public void enforce(JoinPoint jp, RequiresSupportAccess requiresSupportAccess) {
        UUID tenantId = resolveTenantId(jp);
        UUID agentUserId = resolveAgentUserId();

        if (requiresSupportAccess.mode() == RequiresSupportAccess.AccessMode.WRITE) {
            guard.requireWriteAccess(agentUserId, tenantId);
        } else {
            guard.requireReadOnlyAccess(agentUserId, tenantId);
        }
    }

    private UUID resolveTenantId(JoinPoint jp) {
        MethodSignature sig = (MethodSignature) jp.getSignature();
        Parameter[] params = sig.getMethod().getParameters();
        Object[] args = jp.getArgs();
        for (int i = 0; i < params.length; i++) {
            if ("tenantId".equals(params[i].getName()) && args[i] instanceof UUID id) {
                return id;
            }
        }
        throw new IllegalStateException(
                "@RequiresSupportAccess requires a 'tenantId' UUID parameter on " + sig.getName());
    }

    private UUID resolveAgentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof JwtPrincipal principal)) {
            throw new IllegalStateException("No authenticated JWT principal in SecurityContext");
        }
        return UUID.fromString(principal.subject());
    }
}
