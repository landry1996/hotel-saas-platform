# SaaS Plans, Feature Flags & Usage Metering

## Vue d'ensemble

Ce document décrit l'implémentation du système de monétisation SaaS intégré dans `platform-core`.  
L'architecture repose sur trois piliers cohérents : **Plans**, **Feature Flags**, **Usage Metering**.

---

## 1. Plans SaaS

### Définition (`SaasPlan.java`)

Les plans sont définis **en code** (enum), pas en base de données.  
Cela garantit que la définition des fonctionnalités est versionnée avec le code source.

| Plan | Fonctionnalités incluses | Limites mensuelles |
|------|--------------------------|--------------------|
| **STARTER** | Guests, Inventory, Booking, Billing, Email | 500 réservations, 1 000 guests, 10 000 appels API |
| **BUSINESS** | STARTER + Pricing, Loyalty, Restaurant, Distribution, SMS, Service Ops, Concierge | 5 000 réservations, 20 000 guests, 100 000 appels API |
| **ENTERPRISE** | Toutes les fonctionnalités | Illimité |

### Fonctionnalités contrôlables (`PlanFeature.java`)

```
STARTER       : GUEST_MANAGEMENT, ROOM_INVENTORY, BOOKING, BILLING, NOTIFICATIONS_EMAIL
BUSINESS      : + PRICING, LOYALTY, RESTAURANT, DISTRIBUTION, REPORTING_BASIC,
                  NOTIFICATIONS_SMS, SERVICE_OPS, CONCIERGE
ENTERPRISE    : + REVENUE_INTELLIGENCE, DIGITAL_GUEST_JOURNEY, HOUSEKEEPING,
                  EVENTS, STAFF_MANAGEMENT, FINANCE_ADVANCED, AUDIT_COMPLIANCE,
                  API_ACCESS, NOTIFICATIONS_WHATSAPP, MULTI_PROPERTY
```

### Métriques mesurées (`MeterKey.java`)

```
RESERVATIONS, GUESTS, API_CALLS, NOTIFICATIONS_SENT,
INVOICES_ISSUED, LOYALTY_TRANSACTIONS, DISTRIBUTION_SYNCS, ACTIVE_STAFF_MEMBERS
```

---

## 2. Souscriptions Tenant

### Modèle de données

Table `platform.tenant_subscription` :

| Colonne | Type | Description |
|---------|------|-------------|
| `id` | UUID | Clé primaire |
| `tenant_id` | UUID | Référence `platform.tenant` (UNIQUE) |
| `plan_code` | VARCHAR(30) | STARTER / BUSINESS / ENTERPRISE |
| `status` | VARCHAR(20) | TRIAL / ACTIVE / PAST_DUE / CANCELLED |
| `trial_ends_at` | TIMESTAMPTZ | Fin de période d'essai (14j par défaut) |
| `current_period_start` | TIMESTAMPTZ | Début de la période de facturation |
| `current_period_end` | TIMESTAMPTZ | Fin de la période de facturation |

### Cycle de vie

```
Provisioning → TRIAL (14j, plan STARTER)
  → activate() → ACTIVE
  → upgradePlan(BUSINESS|ENTERPRISE) → ACTIVE
  → cancel() → CANCELLED
```

### Provisioning automatique

À chaque provisioning d'un nouveau tenant, le step `CreateSubscriptionStep` (order=50)  
crée automatiquement une souscription TRIAL STARTER de 14 jours.

### API REST

```
GET    /api/platform/plans                          → catalogue des plans
GET    /api/platform/tenants/{id}/subscription      → souscription courante
POST   /api/platform/tenants/{id}/subscription      → créer une souscription trial
PUT    /api/platform/tenants/{id}/subscription/plan → changer de plan
PUT    /api/platform/tenants/{id}/subscription/activate
PUT    /api/platform/tenants/{id}/subscription/cancel
```

---

## 3. Feature Flags

### Logique d'évaluation (priorité décroissante)

```
1. Override per-tenant (table tenant_feature_flag)  ← priorité absolue
2. Plan de la souscription active                   ← fallback
3. false (pas de souscription / souscription inactive)
```

Un override peut **activer** une fonctionnalité au-dessus du plan (ex : beta feature pour un tenant),  
ou **désactiver** une fonctionnalité incluse dans le plan (ex : suspension partielle).

### Table `platform.tenant_feature_flag`

| Colonne | Description |
|---------|-------------|
| `tenant_id` + `feature_key` | Clé unique par tenant/feature |
| `enabled` | true = activer, false = désactiver |
| `override_reason` | Raison de l'override (audit) |

### API REST

```
GET    /api/platform/tenants/{id}/feature-flags              → liste des overrides
GET    /api/platform/tenants/{id}/feature-flags/{feature}/check → true/false
PUT    /api/platform/tenants/{id}/feature-flags/{feature}    → créer/modifier override
DELETE /api/platform/tenants/{id}/feature-flags/{feature}    → supprimer override
```

### AOP Guard : `@RequiresFeature`

Annotation placée sur n'importe quelle méthode d'un use case ou controller :

```java
@RequiresFeature(PlanFeature.LOYALTY)
public LoyaltyAccountDto enroll(UUID guestId) { ... }

@RequiresFeature(PlanFeature.REVENUE_INTELLIGENCE)
public ForecastDto getForecast(LocalDate from, LocalDate to) { ... }
```

Le `FeatureGuardAspect` intercepte l'appel, résout le tenant courant via `TenantContextHolder`,  
et lève `FeatureNotAvailableException` (HTTP 402 Payment Required) si la feature n'est pas disponible.

---

## 4. Usage Metering

### Modèle de données

Table `platform.usage_meter` :

| Colonne | Description |
|---------|-------------|
| `tenant_id` + `meter_key` + `period_start` | Clé unique par tenant/mètre/période |
| `quantity` | Compteur cumulatif (BIGINT) |
| `period_start` / `period_end` | Bornes de la période mensuelle |

La période est toujours le **mois civil courant** (1er → dernier jour du mois).  
L'incrémentation est atomique : `UPDATE ... SET quantity = quantity + :delta`.

### Vérification de limite

```java
usageMeteringService.isWithinLimit(tenantId, MeterKey.RESERVATIONS)
```

Retourne `false` quand `quantity >= limit`. Peut être utilisé comme gate avant toute création.

### API REST

```
GET /api/platform/tenants/{id}/usage                    → résumé de tous les mètres
GET /api/platform/tenants/{id}/usage/{meterKey}         → résumé d'un mètre
GET /api/platform/tenants/{id}/usage/{meterKey}/within-limit → true/false
```

### Enregistrement depuis un module domaine

```java
// Dans un application service (ex : BookingApplicationService)
usageMeteringService.recordByCode(tenantCode, MeterKey.RESERVATIONS, 1L);
```

---

## 5. Gestion des erreurs

| Exception | HTTP | Description |
|-----------|------|-------------|
| `FeatureNotAvailableException` | 402 Payment Required | Feature non incluse dans le plan |
| `NotFoundException` | 404 | Souscription introuvable |

La réponse 402 inclut le nom de la feature dans le corps :
```json
{
  "title": "Feature Not Available",
  "status": 402,
  "detail": "Feature not available on current plan: LOYALTY",
  "feature": "LOYALTY"
}
```

---

## 6. Fichiers créés/modifiés

### Nouveaux fichiers — `platform-core`

**Domain**
- `domain/model/PlanFeature.java`
- `domain/model/MeterKey.java`
- `domain/model/SaasPlan.java`
- `domain/model/TenantSubscription.java`
- `domain/model/FeatureFlagOverride.java`
- `domain/model/UsageMeter.java`

**Application**
- `application/dto/PlanDto.java`
- `application/dto/TenantSubscriptionDto.java`
- `application/dto/FeatureFlagDto.java`
- `application/dto/UsageSummaryDto.java`
- `application/service/SubscriptionApplicationService.java`
- `application/service/FeatureAccessService.java`
- `application/service/UsageMeteringService.java`

**Infrastructure — Persistence**
- `infrastructure/persistence/entity/TenantSubscriptionJpaEntity.java`
- `infrastructure/persistence/entity/FeatureFlagJpaEntity.java`
- `infrastructure/persistence/entity/UsageMeterJpaEntity.java`
- `infrastructure/persistence/repository/TenantSubscriptionJpaRepository.java`
- `infrastructure/persistence/repository/FeatureFlagJpaRepository.java`
- `infrastructure/persistence/repository/UsageMeterJpaRepository.java`

**Infrastructure — AOP**
- `infrastructure/aop/RequiresFeature.java`
- `infrastructure/aop/FeatureGuardAspect.java`
- `infrastructure/aop/FeatureNotAvailableException.java`

**Infrastructure — Web**
- `infrastructure/web/SubscriptionController.java`
- `infrastructure/web/FeatureFlagController.java`
- `infrastructure/web/UsageMeteringController.java`
- `infrastructure/web/PlatformExceptionHandler.java`

### Nouveaux fichiers — `tenant-provisioning`
- `application/pipeline/step/CreateSubscriptionStep.java`
- `src/main/resources/db/platform/V6__platform_subscription_feature_flags.sql`

### Corrigé
- `notification-management` test `NotificationApplicationServiceTest.java`

---

## 7. Intégration dans les modules domaine

Pour protéger une fonctionnalité dans un module existant, deux étapes :

**Étape 1 — Annoter la méthode :**
```java
@RequiresFeature(PlanFeature.LOYALTY)
@Override
public LoyaltyAccountDto enroll(EnrollGuestCommand cmd) { ... }
```

**Étape 2 — Injecter le metering :**
```java
@Autowired UsageMeteringService meteringService;

// En début de méthode create :
meteringService.recordByCode(tenantCode, MeterKey.RESERVATIONS, 1L);
```

Le module domaine n'a aucune dépendance directe vers `platform-core` (c'est `hotel-boot-app`  
qui assemble tout dans le même contexte Spring — l'aspect s'applique par proxy).
