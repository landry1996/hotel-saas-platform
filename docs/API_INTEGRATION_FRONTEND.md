# API Integration — Frontend ↔ Backend

## Architecture de la connexion

```
Angular SPA  →  proxy.conf.json (/api → http://localhost:8080)
             →  tenantInterceptor  (X-Tenant-Code header)
             →  jwtInterceptor     (Authorization: Bearer token)
             →  errorInterceptor   (401 → logout)
```

## Activer / désactiver les mocks

Modifier `src/environments/environment.ts` :

```typescript
export const environment = {
  production: false,
  apiUrl: '/api',
  apiBaseUrl: 'http://localhost:8080/api',
  useMocks: false,     // ← true = données locales, false = vrais appels HTTP
  onboardingMock: false,
};
```

| `useMocks` | Comportement |
|-----------|-------------|
| `false`   | Appels HTTP réels vers le backend Spring Boot. Si le backend est indisponible, une erreur claire s'affiche dans le composant. |
| `true`    | Données mock locales avec délai simulé (200–500 ms). Aucun appel réseau. |

## Proxy Angular (dev)

`proxy.conf.json` redirige `/api/*` → `http://localhost:8080/*`.  
S'assurer que le backend tourne sur le port **8080** avant de démarrer `ng serve`.

## Headers envoyés automatiquement

| Header | Valeur | Intercepteur |
|--------|--------|--------------|
| `X-Tenant-Code` | Code tenant résolu par `TenantContextService` (subdomain → `?tenant=` → `royal-palm` par défaut) | `tenantInterceptor` |
| `Authorization` | `Bearer <jwt_token>` depuis `localStorage['hotel_token']` | `jwtInterceptor` |
| `X-Request-Id` | Généré côté backend si absent | automatique |

---

## Services connectés

### GuestService → `/api/guests`

| Méthode | HTTP | Endpoint backend | Mapping DTO |
|---------|------|-----------------|-------------|
| `getAll(page, size, search)` | GET | `/api/guests` | `GuestDto.nom/prenom` → `lastName/firstName` |
| `getById(id)` | GET | `/api/guests/{id}` | idem |
| `create(guest)` | POST | `/api/guests` | Frontend → `RegisterGuestCommand{nom, prenom, email, telephone, nationalite}` |
| `update(id, guest)` | PUT | `/api/guests/{id}` | idem |

**Champs non disponibles depuis le backend** (valeurs par défaut appliquées) :
- `loyaltyTier` → `'BRONZE'`
- `loyaltyPoints` → `0`
- `totalStays` → `0`
- `lastStay` → `null`

**Énumérations** — `GuestStatus` est identique des deux côtés : `ACTIVE | INACTIVE | BLACKLISTED | VIP`.

---

### StaffService → `/api/staff`

| Méthode | HTTP | Endpoint backend |
|---------|------|-----------------|
| `getAll(role?)` | GET | `/api/staff[?role=HOUSEKEEPER]` |
| `getById(id)` | GET | `/api/staff/{id}` |
| `invite(payload)` | POST | `/api/staff` |
| `suspend(id)` | PATCH | `/api/staff/{id}/status?status=INACTIVE` |
| `activate(id)` | PATCH | `/api/staff/{id}/status?status=ACTIVE` |

**Mapping des rôles** (backend → frontend) :

| Backend | Frontend |
|---------|----------|
| `MANAGER` | `MANAGER` |
| `RECEPTIONIST`, `FRONT_DESK` | `RECEPTIONIST` |
| `HOUSEKEEPER`, `MAINTENANCE`, `SECURITY` | `HOUSEKEEPING` |
| `CONCIERGE`, `WAITER` | `CONCIERGE` |
| `CHEF` | `MANAGER` |

**Mapping des statuts** : `ON_LEAVE` et `INACTIVE` → `SUSPENDED`. Le statut `INVITED` n'existe pas côté backend.

**Champs non disponibles depuis le backend** : `department` (→ `''`), `lastLogin` (→ `null`).

---

### BillingService → `/api/billing/invoices`

| Méthode | HTTP | Endpoint backend |
|---------|------|-----------------|
| `getAll()` | GET | `/api/billing/invoices` |
| `getStats()` | — | Calculé client-side depuis `getAll()` |
| `create()` | **MOCK ONLY** | Nécessite `stayId` (UUID) — non disponible depuis le formulaire |
| `recordPayment()` | **MOCK ONLY** | Nécessite `reservationId + amount + currency + method` |

**Mapping `InvoiceStatus`** (backend → frontend) :

| Backend | Frontend |
|---------|----------|
| `PAID` | `PAID` |
| `CANCELLED` | `CANCELLED` |
| `DRAFT`, `ISSUED`, `PARTIALLY_PAID` | `PENDING` ou `OVERDUE` (calculé selon `dueAt`) |

**Champs non disponibles** : `clientName` (→ `"Séjour {stayId[:8]}"`), `clientEmail` (→ `''`), `dueAt` (→ issuedAt + 30 jours).

---

### RoomService → `/api/inventory/rooms` + `/api/inventory/room-types`

| Méthode | HTTP | Endpoint backend |
|---------|------|-----------------|
| `getAll(status?)` | GET | `forkJoin(GET /inventory/rooms, GET /inventory/room-types)` |
| `getById(id)` | GET | `forkJoin(GET /inventory/rooms/{id}, GET /inventory/room-types)` |
| `updateStatus(id, s)` | PATCH | `/api/inventory/rooms/{id}/status?status={s}` |
| `create()` | **MOCK ONLY** | Nécessite `roomTypeId` (UUID) — non disponible depuis le formulaire |

**Mapping `RoomStatus`** :

| Backend | Frontend |
|---------|----------|
| `AVAILABLE` | `AVAILABLE` |
| `OCCUPIED`, `RESERVED` | `OCCUPIED` |
| `CLEANING` | `CLEANING` |
| `MAINTENANCE`, `OUT_OF_ORDER` | `MAINTENANCE` |

---

### BookingService → `/api/bookings`

| Méthode | HTTP | Endpoint backend |
|---------|------|-----------------|
| `getAll(filters)` | GET | `forkJoin(GET /bookings, GET /guests, GET /inventory/rooms, GET /inventory/room-types)` |
| `getDetail(id)` | GET | `forkJoin(GET /bookings/{id}, …)` |
| `checkIn(id)` | POST | `/api/bookings/{id}/check-in` |
| `checkOut(id)` | POST | `/api/bookings/{id}/check-out` |
| `cancel(id)` | POST | `/api/bookings/{id}/cancel` |
| `create()` | **MOCK ONLY** | Nécessite `guestId` + `roomId` (UUIDs) — non disponibles depuis le formulaire |

**Note** : `getAll()` fait 4 appels parallèles (`forkJoin`) pour résoudre les noms de clients et de chambres. Le backend ne fournit pas de vue enrichie directement.

**Mapping `ReservationStatus`** : identique des deux côtés (`PENDING | CONFIRMED | CANCELLED | NO_SHOW | CHECKED_IN | CHECKED_OUT`).

---

## Services mock-only (pas d'endpoint backend disponible)

| Service | Raison |
|---------|--------|
| `TenantBrandingService` | Aucun endpoint `/api/branding` dans le backend actuel |
| `TenantDomainService` | Endpoint `/api/platform/tenants/{tenantId}/domains` réservé aux admins plateforme (rôle `PLATFORM_SUPER_ADMIN`). Les managers d'hôtel n'y ont pas accès. |
| `SupportAccessService` | Endpoint `/api/platform/admin/support-access` réservé aux rôles `PLATFORM_SUPER_ADMIN / PLATFORM_SUPPORT`. Le flux d'approbation tenant→plateforme nécessite un design dédié. |

---

## Méthodes mock-only dans les services connectés

| Service | Méthode | Raison |
|---------|---------|--------|
| `BookingService` | `create()` | Nécessite `guestId` + `roomId` (UUID). Formulaire actuel = texte libre. |
| `RoomService` | `create()` | Nécessite `roomTypeId` (UUID). Formulaire actuel = type en texte libre. |
| `BillingService` | `create()`, `recordPayment()` | `create()` nécessite `stayId`. `recordPayment()` nécessite `reservationId + amount + currency + method`. |

---

## Gestion des erreurs

Quand `useMocks: false` et le backend est indisponible :
- Les services propagent l'erreur HTTP (pas de fallback silencieux)
- Les composants affichent un bandeau rouge : "Impossible de charger les données. Vérifiez la connexion au backend."
- L'erreur est loggée dans la console : `[ServiceName] <HttpErrorResponse>`
- Le `errorInterceptor` déclenche un `logout()` automatique sur 401

---

## Roadmap d'intégration complète

Pour connecter les méthodes actuellement mock-only :

| Priorité | Action |
|----------|--------|
| 🔴 Haute | Ajouter un sélecteur de client (autocomplete `/api/guests?email=`) dans le formulaire "Nouvelle réservation" pour résoudre le `guestId` |
| 🔴 Haute | Ajouter un sélecteur de chambre (dropdown `/api/inventory/rooms`) dans le formulaire pour résoudre le `roomId` |
| 🟡 Moyenne | Ajouter un sélecteur de type de chambre (dropdown `/api/inventory/room-types`) dans "Ajouter une chambre" |
| 🟡 Moyenne | Créer un endpoint backend `GET /api/billing/invoices` enrichi avec les données client/réservation, ou exposer une vue dénormalisée |
| 🟡 Moyenne | Concevoir un flux "Enregistrer paiement" complet : modal avec montant, devise, méthode → `POST /api/billing/payments` |
| 🟢 Basse | Créer un endpoint `/api/settings/branding` pour la gestion de l'identité visuelle |
| 🟢 Basse | Exposer une vue tenant des accès support (lecture seule) via un endpoint dédié avec rôle `TENANT_MANAGER` |
