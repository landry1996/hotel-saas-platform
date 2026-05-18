package com.toltect.hotelplatform.platform.core.domain.model;

public enum PlatformRole {

    /** Full control over the platform — tenant lifecycle, billing, security. */
    PLATFORM_SUPER_ADMIN,

    /** Can request scoped, audited support access to tenant data. */
    PLATFORM_SUPPORT,

    /** Read-only access to billing, subscriptions, and payment data. */
    PLATFORM_BILLING_ADMIN,

    /** Read-only access to audit logs, compliance reports, security events. */
    PLATFORM_SECURITY_AUDITOR,

    /** Primary owner of a hotel tenant. */
    TENANT_OWNER,

    /** Hotel administrator with full tenant-level access. */
    TENANT_ADMIN,

    /** Regular hotel staff with limited, role-scoped access. */
    TENANT_STAFF;

    public boolean isPlatformLevel() {
        return name().startsWith("PLATFORM_");
    }

    public String toRoleAuthority() {
        return "ROLE_" + name();
    }
}
