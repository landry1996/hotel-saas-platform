package com.toltect.hotelplatform.platform.core.infrastructure.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as requiring an active, non-expired support-access grant.
 * The annotated method must declare a parameter named {@code tenantId} of type {@link java.util.UUID}.
 * The AOP aspect {@link SupportAccessEnforcementAspect} intercepts the call, extracts
 * the tenantId, resolves the caller's userId from the SecurityContext, and enforces the
 * grant via {@link SupportAccessGuard}.
 *
 * <p>Usage:
 * <pre>
 * {@literal @}RequiresSupportAccess(mode = AccessMode.READ)
 * public SomeDto getTenantDiagnostics(UUID tenantId) { ... }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresSupportAccess {
    AccessMode mode() default AccessMode.READ;

    enum AccessMode { READ, WRITE }
}
