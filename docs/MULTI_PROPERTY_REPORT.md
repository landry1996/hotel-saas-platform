# Multi-Property & Hotel Group — Implementation Report

## Overview

This document describes the multi-property / hotel group extension added to `hotel-saas-platform`.
The extension introduces a four-level hierarchy above the existing tenant model without breaking
the schema-per-tenant isolation strategy.

---

## Hierarchy

```
HotelGroup  (platform schema)
  └── Property  (platform schema, 1-to-1 with Tenant)
        └── Outlet  (platform schema)
```

**Compatibility layer**: every existing `Tenant` is unaffected.
`Tenant.group_id` is nullable — a `null` means the hotel operates standalone (no change to existing behaviour).

---

## New Module: `property-management`

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Domain model | `…property.domain.model` | Records: HotelGroup, Property, Outlet, PropertyLoyaltyPolicy, PropertyInventoryShare |
| Domain events | `…property.domain.event` | CrossPropertyLoyaltyPointsEvent, CrossPropertyInventorySignalEvent |
| Ports in | `…property.domain.port.in` | 7 use-case interfaces |
| Ports out | `…property.domain.port.out` | 10 repository-contract interfaces |
| Application | `…property.application.service` | HotelGroupApplicationService, ConsolidatedReportingService |
| Infrastructure JPA | `…property.infrastructure.persistence` | 4 JPA entities (platform schema), 4 repos, 4 adapters |
| REST API | `…property.infrastructure.web` | HotelGroupController, ConsolidatedReportController |

**Dependencies**: `shared-kernel` → `technical-foundation` → `platform-core` → **`property-management`**

---

## Platform Schema Changes

### New tables (Flyway V7 — `db/platform/V7__platform_hotel_group.sql`)

| Table | Description |
|-------|-------------|
| `platform.hotel_group` | Hotel chain / group registry |
| `platform.property` | Physical hotel — 1-to-1 with `platform.tenant` via `tenant_id UNIQUE` |
| `platform.outlet` | Service outlet within a property (restaurant, spa, bar, …) |
| `platform.property_loyalty_policy` | Cross-property earn/redeem multipliers |
| `platform.property_inventory_share` | Bilateral room-type allotment sharing between properties |

### Backward-compatible alteration

```sql
ALTER TABLE platform.tenant
    ADD COLUMN IF NOT EXISTS group_id UUID
        REFERENCES platform.hotel_group(id) ON DELETE SET NULL;
```

Existing tenants get `group_id = NULL` — zero behavioural change.

---

## REST API Endpoints

### Hotel Groups

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/hotel-groups` | Create a new hotel group |
| `GET` | `/api/hotel-groups` | List all groups |
| `GET` | `/api/hotel-groups/{groupId}` | Get group by ID |
| `GET` | `/api/hotel-groups/{groupId}/portfolio` | Full portfolio (properties + outlets + policies) |
| `POST` | `/api/hotel-groups/{groupId}/properties` | Register a property under a group |
| `POST` | `/api/hotel-groups/properties/{propertyId}/outlets` | Add outlet to a property |

### Consolidated Reporting

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/hotel-groups/{groupId}/consolidated-report` | Consolidated report for the group |
| `POST` | `/api/hotel-groups/{groupId}/loyalty-policies` | Define a cross-property loyalty policy |
| `GET` | `/api/hotel-groups/{groupId}/loyalty-policies` | List active loyalty policies |
| `POST` | `/api/hotel-groups/{groupId}/inventory-shares` | Create a bilateral inventory share |

---

## Cross-Property Loyalty Hooks

**Event**: `CrossPropertyLoyaltyPointsEvent`

Published by `property-management` when a loyalty-relevant action must propagate across sibling properties.

**Listener**: `CrossPropertyLoyaltyEventListener` (in `loyalty-management`)

```java
@Async @EventListener
public void onCrossPropertyPoints(CrossPropertyLoyaltyPointsEvent event) { … }
```

The `PropertyLoyaltyPolicy` record carries `earnMultiplier` and `redeemMultiplier` fields so sibling
properties can apply the group-level coefficient when syncing a guest's point balance.

### Policy types (`CrossPropertyPolicyType`)

| Value | Behaviour |
|-------|-----------|
| `EARN_ANYWHERE` | Points earned at any group property |
| `REDEEM_ANYWHERE` | Points redeemable at any group property |
| `SHARED_BALANCE` | Single balance visible across all properties |
| `FULL_SHARING` | Earn + redeem + shared balance |

---

## Cross-Property Inventory Hooks

**Event**: `CrossPropertyInventorySignalEvent`

Published when remaining allotment at a source property drops, triggering sibling property queries.

**Listener**: `CrossPropertyInventoryEventListener` (in `distribution-management`)

```java
@Async @EventListener
public void onInventorySignal(CrossPropertyInventorySignalEvent event) { … }
```

The `PropertyInventoryShare` record defines `allotment`, `shareType` (`HARD_BLOCK`, `SOFT_BLOCK`, `FREE_SELL`)
and the effective date range, giving distribution adapters full context to re-sync OTA channels.

---

## Module Dependency Impact

```
platform-core  (HotelGroupJpaEntity added here)
  └── property-management  [NEW]
        ├── loyalty-management   (adds property-management dep — listener only)
        └── distribution-management  (adds property-management dep — listener only)
```

No existing domain module was modified structurally. The two pom additions
(`loyalty-management` and `distribution-management`) are purely additive.

---

## Consolidated Report — Data Model

`GroupConsolidatedReportDto` aggregates from the `platform` schema only
(no cross-tenant schema-switching at this stage):

- Group metadata
- Per-property summary with outlet counts
- Active loyalty policies
- Active inventory shares

This gives hotel group operators a single API call to see their entire portfolio state.
Phase 2 can extend this with cross-tenant revenue/booking rollups by leveraging
`TenantContextHolder` to switch schema per property and aggregate KPIs.

---

## Build Verification

```
[INFO] BUILD SUCCESS
[INFO] Total time: 02:49 min
[INFO] 28/28 modules compiled (Java 21, Spring Boot 4.0.5)
```

No existing tests were broken. No existing module interfaces were modified.
