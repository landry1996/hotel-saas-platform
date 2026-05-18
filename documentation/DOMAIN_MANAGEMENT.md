# Domain Management

---

## Why a hybrid approach?

Every hotel onboarded on Hotel SaaS Platform needs a working URL from day one — before any DNS record has been configured, before any branding decision has been made.

The platform therefore uses a **hybrid domain model**:

| Type | Example | Created | Verified | Premium |
|------|---------|---------|---------|---------|
| Platform subdomain | `royal-palm.hotelplatform.com` | Automatically at onboarding | Immediately (always trusted) | No — included for all plans |
| Custom domain | `app.royalpalm.mu` | Manually by the hotel manager | After DNS verification | Yes — Business/Enterprise plans |

---

## Platform subdomain (automatic)

### How it is generated

When a new hotel is provisioned via `POST /api/platform/provisioning/tenants`, the system:

1. Normalizes the `tenantCode` to be DNS-safe: lowercase, hyphens only
2. Appends the configured `base-domain`
3. Saves a `TenantDomain` record with `domainType=SUBDOMAIN`, `isVerified=true`, `isPrimary=true`, `sslStatus=ACTIVE`

```
tenantCode: "royal-palm"
baseDomain: "hotelplatform.com"
→ Generated FQDN: "royal-palm.hotelplatform.com"
```

### DNS requirement (one-time platform setup)

A single wildcard DNS record routes all subdomains to the platform:

```
*.hotelplatform.com  →  CNAME  →  your-load-balancer.example.com
```

This is configured once by the platform operator. No DNS action is required per hotel.

### Security

The subdomain is always `isVerified=true`. The `JpaTenantDirectoryService` only resolves tenants for **verified** domains — preventing any unverified custom domain from being used for routing before it has been explicitly confirmed.

---

## Custom domain (optional, premium)

### Business flow

```
Hotel manager adds custom domain
    → Domain created: verified=false, primary=false, sslStatus=PENDING
    → DNS instructions returned (CNAME + TXT records)
    → Manager configures DNS records at their registrar
    → Manager triggers verification via API
    → Verification adapter checks DNS records
    → On success: verified=true, sslStatus=ACTIVE
    → Manager can optionally promote to primary
```

### Adding a custom domain

```http
POST /api/platform/tenants/{tenantId}/domains/custom
Content-Type: application/json

{
  "fqdn": "app.royalpalm.mu"
}
```

Response:

```json
{
  "id": "uuid",
  "fqdn": "app.royalpalm.mu",
  "domainType": "CUSTOM_DOMAIN",
  "primary": false,
  "verified": false,
  "sslStatus": "PENDING",
  "verificationToken": "3f2a1b...",
  "dnsInstructions": {
    "cnameHost": "app.royalpalm.mu",
    "cnameTarget": "cname.hotelplatform.com",
    "txtHost": "_hotelplatform-verification.app.royalpalm.mu",
    "txtValue": "3f2a1b..."
  }
}
```

### DNS records to configure

The hotel manager must configure **two DNS records** at their domain registrar:

```
Type  Host                                          Value
CNAME app.royalpalm.mu                            → cname.hotelplatform.com
TXT   _hotelplatform-verification.app.royalpalm.mu → 3f2a1b...
```

The CNAME routes HTTP traffic to the platform. The TXT record proves domain ownership.

### Domain verification

```http
POST /api/platform/tenants/{tenantId}/domains/{domainId}/verify
```

The platform calls `DomainVerificationPort.verify(fqdn, token)`. In development/mock mode, this always succeeds. In production, replace with a DNS lookup adapter (Cloudflare, Route53, or standard DNS resolver).

On success:

```json
{
  "verified": true,
  "sslStatus": "ACTIVE"
}
```

On failure, an HTTP 422 is returned with the reason.

---

## Setting the primary domain

The **primary domain** is the canonical URL for the hotel. One domain per tenant can be primary.

Rules:
- The platform subdomain is primary by default
- A custom domain can become primary **only after it is verified**
- The subdomain always remains active as a fallback — it can never be deleted

```http
POST /api/platform/tenants/{tenantId}/domains/{domainId}/primary
```

---

## Deleting a domain

```http
DELETE /api/platform/tenants/{tenantId}/domains/{domainId}
```

Guards enforced:
- The platform subdomain (`SUBDOMAIN` type) **cannot be deleted** — it is the permanent fallback
- The last domain of a tenant **cannot be deleted** — a tenant must always have at least one reachable domain
- If the deleted domain was primary, the platform subdomain is automatically promoted back to primary

---

## Tenant resolution by Host header

`DomainTenantResolver` reads `request.getServerName()` on every request and looks up the tenant in `platform.tenant_domain`:

```
Request arrives at royal-palm.hotelplatform.com
    → TenantResolutionFilter → DomainTenantResolver
    → JpaTenantDirectoryService.findActiveByDomain("royal-palm.hotelplatform.com")
    → SELECT from platform.tenant_domain WHERE fqdn = '...' AND is_verified = true
    → Tenant found: code="royal-palm", schema="htl_royal_palm"
    → TenantContextHolder.set(...)
    → Hibernate uses search_path = htl_royal_palm
```

Only **verified** domains resolve to a tenant. Unverified custom domains are ignored at the resolver level, preventing routing before DNS ownership is confirmed.

Resolution priority (full chain):

```
1. Domain (Host header) — verified domains only
2. JWT claim             — "tenant" field in JWT payload
3. X-Tenant-Code header  — explicit tenant code
```

---

## Feature flag: custom domains

Custom domains are a premium feature. The `TenantCapabilityPort` interface controls access:

```java
public interface TenantCapabilityPort {
    boolean supportsCustomDomain(UUID tenantId);
}
```

Current implementation: `PermissiveTenantCapabilityAdapter` — always returns `true`. Replace with a subscription plan check when the billing engine is ready:

```java
@Component
public class SubscriptionAwareTenantCapabilityAdapter implements TenantCapabilityPort {
    @Override
    public boolean supportsCustomDomain(UUID tenantId) {
        return subscriptionService.getPlan(tenantId).allows(Feature.CUSTOM_DOMAIN);
    }
}
```

---

## Configuration

```yaml
# application.yml
hotelplatform:
  platform:
    domains:
      base-domain: hotelplatform.com               # Production base domain
      custom-domain-cname-target: cname.hotelplatform.com  # CNAME target for custom domains
      verification-txt-prefix: _hotelplatform-verification # TXT record prefix
      verification-mode: mock                       # mock | dns
```

| Property | Description |
|----------|-------------|
| `base-domain` | Used to build `{tenantCode}.{base-domain}` |
| `custom-domain-cname-target` | Shown in DNS instructions |
| `verification-txt-prefix` | Prefix for the TXT verification record |
| `verification-mode` | `mock` = always succeeds; `dns` = real DNS lookup (requires adapter) |

---

## Extending with a real DNS verification adapter

To wire Cloudflare or Route53:

1. Create a new class implementing `DomainVerificationPort`
2. Annotate with `@Component` and `@ConditionalOnProperty(... havingValue = "dns")`
3. Set `verification-mode: dns` in production config
4. The `MockDomainVerificationAdapter` deactivates automatically (`matchIfMissing = true` only applies to mock)

```java
@Component
@ConditionalOnProperty(
    prefix = "hotelplatform.platform.domains",
    name = "verification-mode",
    havingValue = "dns"
)
public class DnsTxtVerificationAdapter implements DomainVerificationPort {
    @Override
    public DomainVerificationResult verify(String fqdn, String token) {
        // Lookup TXT record: _hotelplatform-verification.{fqdn}
        // Check if any TXT value equals token
    }
}
```

---

## REST API reference

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/platform/tenants/{id}/domains` | List all domains for a tenant |
| `POST` | `/api/platform/tenants/{id}/domains/custom` | Add a custom domain |
| `POST` | `/api/platform/tenants/{id}/domains/{domainId}/verify` | Trigger domain verification |
| `POST` | `/api/platform/tenants/{id}/domains/{domainId}/primary` | Set as primary domain |
| `DELETE` | `/api/platform/tenants/{id}/domains/{domainId}` | Delete a domain |

---

## Multi-tenant security impact

Because `JpaTenantDirectoryService` now filters `is_verified = true`, an attacker cannot:

- Register an unverified custom domain pointing to another tenant's FQDN and gain access to that tenant's data
- Use an unverified domain to resolve any tenant at all — requests will fall through to the header/JWT resolver chain

The platform subdomain is always safe because it is system-generated with `verified=true` and can only be created during the provisioning pipeline — not via the public API.
