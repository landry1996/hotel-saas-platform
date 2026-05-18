# Hotel SaaS Platform — Architecture Frontend

> Document de référence. À maintenir à jour lors de chaque évolution structurelle.

---

## Vue d'ensemble — 4 portails distincts

```
┌─────────────────────────────────────────────────────────────┐
│                   hotel-saas-platform                        │
│                                                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   PUBLIC     │  │ TENANT APP   │  │ PLATFORM ADMIN   │  │
│  │  /  /signup  │  │  /app/*      │  │ /platform-admin/*│  │
│  │  /login      │  │              │  │                  │  │
│  │  /demo-req.  │  │  Back-office │  │  SaaS Admin      │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
│                                                             │
│  ┌──────────────────────┐  ┌─────────────────────────────┐  │
│  │   HÔTEL PUBLIC       │  │   PORTAIL CLIENT FINAL      │  │
│  │   /hotel/*           │  │   /guest/*                  │  │
│  │                      │  │                             │  │
│  │  Site web hôtel      │  │  Mes réservations           │  │
│  │  (branding tenant)   │  │  Pré check-in / Concierge   │  │
│  └──────────────────────┘  └─────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

---

## 1. Espace Public Plateforme

### Routes
| Route | Composant | Description |
|-------|-----------|-------------|
| `/` | `LandingPageComponent` | Landing marketing plateforme |
| `/signup` | `OnboardingComponent` | Wizard d'inscription 5 étapes |
| `/demo-request` | `DemoRequestComponent` | Formulaire demande de démo |
| `/login` | `LoginComponent` | Connexion staff hôtel |
| `/platform-admin/login` | `PlatformAdminLoginComponent` | Connexion équipe plateforme |

### Fichiers
```
src/app/features/
├── landing/            → LandingPageComponent
├── onboarding/         → OnboardingComponent (signup wizard)
├── auth/login/         → LoginComponent (tenant staff)
├── public/
│   └── demo-request/   → DemoRequestComponent
└── platform-admin/
    └── login/          → PlatformAdminLoginComponent
```

### Comportement post-login (`/login`)
```typescript
// login.component.ts
if (auth.isPlatformAdmin()) → /platform-admin/dashboard
else                        → /app/dashboard
```

---

## 2. Espace Tenant Back-Office (`/app/*`)

### Routes
| Route | Composant | Description |
|-------|-----------|-------------|
| `/app/dashboard` | `DashboardComponent` | Tableau de bord hôtel |
| `/app/bookings` | `BookingsComponent` | Gestion réservations |
| `/app/guests` | `GuestsComponent` | Gestion clients |
| `/app/rooms` | `RoomsComponent` | Gestion chambres |
| `/app/billing` | `TenantBillingComponent` | Facturation |
| `/app/staff` | `TenantStaffComponent` | Personnel |
| `/app/settings` | `TenantSettingsComponent` | Paramètres (shell) |
| `/app/settings/branding` | `BrandingSettingsComponent` | Branding & identité |
| `/app/settings/domains` | `DomainsSettingsComponent` | Domaines custom |
| `/app/support-access` | `TenantSupportAccessComponent` | Historique accès support |

### Guard : `TenantGuard`
```typescript
// core/guards/tenant.guard.ts
if (!isAuthenticated)  → /login
if (isPlatformAdmin)   → /platform-admin/dashboard
else                   → ✅ accès autorisé
```

### Shell
- Composant : `ShellComponent` (layout/shell/)
- Sidebar   : `SidebarComponent` (layout/sidebar/) — nav vers `/app/*`
- Topbar    : `TopbarComponent`

### Redirects de compatibilité
```
/dashboard  → /app/dashboard
/bookings   → /app/bookings
/guests     → /app/guests
/rooms      → /app/rooms
```

---

## 3. Espace Platform Admin (`/platform-admin/*`)

### Routes
| Route | Composant | Description |
|-------|-----------|-------------|
| `/platform-admin/dashboard` | `PlatformAdminDashboardComponent` | KPIs plateforme |
| `/platform-admin/tenants` | `TenantListComponent` | Liste hôtels abonnés |
| `/platform-admin/tenants/:tenantId` | `TenantDetailComponent` | Détail hôtel + modules |
| `/platform-admin/billing` | `PlatformAdminBillingComponent` | Facturation SaaS |
| `/platform-admin/security` | `SecurityAuditComponent` | Sécurité & audit log |
| `/platform-admin/support-access` | `PlatformAdminSupportComponent` | Accès temporaire audité |

### Guard : `PlatformAdminGuard`
```typescript
// core/guards/platform-admin.guard.ts
if (!isAuthenticated)  → /platform-admin/login
if (!isPlatformAdmin)  → /app/dashboard
else                   → ✅ accès autorisé
```

### Shell Platform Admin
- Composant : `PlatformAdminShellComponent` (features/platform-admin/shell/)
- Sidebar dark (#0F172A) avec badge "Platform Admin" gold
- Bouton de réduction de sidebar (collapsed mode)

### Détection rôle plateforme (AuthService)
```typescript
readonly isPlatformAdmin = computed(() =>
  this._user()?.roles?.some(r => r.startsWith('ROLE_PLATFORM_')) ?? false
);
```

---

## 4. Espace Hôtel Public (`/hotel/*`)

### Routes
| Route | Composant | Description |
|-------|-----------|-------------|
| `/hotel` | `HotelPublicHomeComponent` | Page d'accueil de l'hôtel |
| `/hotel/rooms` | `HotelRoomsComponent` | Catalogue chambres |
| `/hotel/rooms/:roomTypeId` | `HotelRoomsComponent` | Détail type de chambre |
| `/hotel/booking` | `HotelBookingComponent` | Formulaire de réservation |
| `/hotel/booking/confirmation` | `BookingConfirmationComponent` | Confirmation réservation |

### Guard : aucun (accès public)

### Shell Hôtel Public
- Composant : `HotelPublicShellComponent`
- Header sticky avec logo + nav + CTA "Mon compte"
- Footer avec liens et copyright
- **Branding dynamique** via `TenantContextService`

### TenantContextService — résolution du tenant
```typescript
// core/services/tenant-context.service.ts
// Ordre de résolution :
// 1. Sous-domaine : royal-palm.hotelplatform.local → "royal-palm"
// 2. Query param : ?tenant=royal-palm (dev)
// 3. Défaut      : "royal-palm" (localhost)
```

---

## 5. Espace Client Final (`/guest/*`)

### Routes
| Route | Composant | Guard | Description |
|-------|-----------|-------|-------------|
| `/guest/login` | `GuestLoginComponent` | public | Connexion client |
| `/guest/register` | `GuestRegisterComponent` | public | Inscription client |
| `/guest/portal` | `GuestPortalComponent` | GuestGuard | Tableau de bord client |
| `/guest/bookings` | `GuestBookingsComponent` | GuestGuard | Mes réservations |
| `/guest/check-in` | `GuestCheckInComponent` | GuestGuard | Pré check-in |
| `/guest/concierge` | `GuestConciergeComponent` | GuestGuard | Services & room service |
| `/guest/invoices` | `GuestInvoicesComponent` | GuestGuard | Mes factures |

### Guard : `GuestGuard`
```typescript
// core/guards/guest.guard.ts
// Vérifie localStorage.getItem('hotel_guest_token')
if (!token) → /guest/login
else        → ✅ accès autorisé
```

### Connexion guest (mock actuel)
- Login mock : stocke `hotel_guest_token` dans localStorage
- À brancher sur API guest auth quand disponible

---

## Structure des fichiers

```
src/app/
├── app.routes.ts                    ← Routing centralisé (4 portails)
├── app.config.ts                    ← Providers Angular
│
├── core/
│   ├── auth/
│   │   ├── auth.service.ts          ← isAuthenticated, isPlatformAdmin, isTenantStaff
│   │   └── auth.guard.ts            ← Guard basique (legacy)
│   ├── guards/
│   │   ├── tenant.guard.ts          ← Protège /app/*
│   │   ├── platform-admin.guard.ts  ← Protège /platform-admin/*
│   │   └── guest.guard.ts           ← Protège /guest/* (portail client)
│   ├── models/
│   │   ├── auth.model.ts
│   │   ├── booking.model.ts
│   │   ├── guest.model.ts
│   │   ├── room.model.ts
│   │   └── onboarding.model.ts
│   ├── services/
│   │   ├── auth.service.ts
│   │   ├── booking.service.ts
│   │   ├── dashboard.service.ts
│   │   ├── guest.service.ts
│   │   ├── room.service.ts
│   │   ├── onboarding.service.ts
│   │   └── tenant-context.service.ts  ← Résolution tenant (subdomain/QP)
│   └── interceptors/
│       ├── jwt.interceptor.ts
│       └── error.interceptor.ts
│
├── layout/                          ← Shell tenant back-office
│   ├── shell/
│   ├── sidebar/                     ← Nav /app/* (8 items)
│   └── topbar/
│
├── features/
│   ├── landing/                     ← /
│   ├── onboarding/                  ← /signup
│   ├── auth/login/                  ← /login (tenant staff)
│   ├── public/
│   │   └── demo-request/            ← /demo-request
│   │
│   ├── platform-admin/              ← /platform-admin/*
│   │   ├── login/                   ← /platform-admin/login
│   │   ├── shell/                   ← Layout admin (sidebar dark)
│   │   ├── dashboard/
│   │   ├── tenants/                 ← list + detail
│   │   ├── billing/
│   │   ├── security/
│   │   └── support-access/
│   │
│   ├── tenant/                      ← Nouvelles pages /app/*
│   │   ├── billing/
│   │   ├── staff/
│   │   ├── settings/
│   │   │   ├── branding/
│   │   │   └── domains/
│   │   └── support-access/
│   │
│   ├── dashboard/                   ← /app/dashboard (existant)
│   ├── bookings/                    ← /app/bookings (existant)
│   ├── guests/                      ← /app/guests (existant)
│   ├── rooms/                       ← /app/rooms (existant)
│   │
│   ├── hotel-public/                ← /hotel/*
│   │   ├── shell/                   ← Layout hôtel (header+footer brandés)
│   │   ├── home/
│   │   ├── rooms/
│   │   └── booking/
│   │       └── confirmation/
│   │
│   └── guest/                       ← /guest/*
│       ├── login/
│       ├── register/
│       ├── portal/
│       ├── bookings/
│       ├── check-in/
│       ├── concierge/
│       └── invoices/
│
└── shared/
    ├── components/
    └── design-system/               ← htl-* components
```

---

## Guards — tableau récapitulatif

| Guard | Fichier | Protège | Condition refus | Redirect |
|-------|---------|---------|-----------------|----------|
| `tenantGuard` | `core/guards/tenant.guard.ts` | `/app/*` | Non authentifié | `/login` |
| `tenantGuard` | idem | `/app/*` | Est platform admin | `/platform-admin/dashboard` |
| `platformAdminGuard` | `core/guards/platform-admin.guard.ts` | `/platform-admin/*` | Non authentifié | `/platform-admin/login` |
| `platformAdminGuard` | idem | `/platform-admin/*` | N'est pas platform admin | `/app/dashboard` |
| `guestGuard` | `core/guards/guest.guard.ts` | `/guest/*` | Pas de guest token | `/guest/login` |

---

## Séparation stricte des rôles

```
JWT roles → ROLE_PLATFORM_*     → isPlatformAdmin = true
JWT roles → ROLE_HOTEL_* / etc  → isTenantStaff = true

isPlatformAdmin → peut accéder à /platform-admin/*
                → BLOQUÉ sur /app/* (redirigé)
                → BLOQUÉ sur /api/** backend (SecurityConfiguration)

isTenantStaff   → peut accéder à /app/*
                → BLOQUÉ sur /platform-admin/* (redirigé)
```

---

## Tenant Resolution (TenantContextService)

```
Accès à /hotel ou /guest
         │
         ▼
  1. window.location.hostname = "royal-palm.hotelplatform.local" ?
     → tenantCode = "royal-palm"
         │
         ▼ (sinon)
  2. ?tenant=royal-palm query param (dev localhost) ?
     → tenantCode = "royal-palm"
         │
         ▼ (sinon)
  3. Défaut : "royal-palm" (dev)
         │
         ▼
  TenantBranding = { hotelName, primaryColor, secondaryColor, logoUrl }
  → Injecté dans HotelPublicShellComponent, HotelPublicHomeComponent, etc.
```

---

## Comment tester chaque espace

### Prérequis
```bash
# Backend
podman compose -f docker/docker-compose.full-stack.yml up -d

# Frontend
cd hotel-frontend
npm start   # http://localhost:4200
```

### 1. Espace public
```
http://localhost:4200/              → Landing
http://localhost:4200/signup        → Wizard inscription
http://localhost:4200/demo-request  → Formulaire démo
http://localhost:4200/login         → Login tenant staff
http://localhost:4200/platform-admin/login → Login admin
```

### 2. Espace tenant staff
```
# Credentials de test :
Email      : manager@royal-palm.local
Password   : Admin@2026
Tenant     : royal-palm

→ http://localhost:4200/login
→ Redirect automatique vers /app/dashboard
```

### 3. Espace platform admin
```
# Credentials platform admin (à créer via V10 migration) :
Email    : admin@hotelplatform.io
Password : Admin@2026
Tenant   : platform

→ http://localhost:4200/platform-admin/login
→ Redirect automatique vers /platform-admin/dashboard
```

### 4. Espace hôtel public
```
http://localhost:4200/hotel             → Page d'accueil hôtel
http://localhost:4200/hotel/rooms       → Catalogue chambres
http://localhost:4200/hotel/booking     → Réservation
http://localhost:4200/hotel?tenant=sunset-mauritius  → Autre tenant
```

### 5. Portail client
```
http://localhost:4200/guest/login       → Connexion guest (mock)
http://localhost:4200/guest/register    → Inscription guest (mock)
http://localhost:4200/guest/portal      → Portail (après login)
```

---

## Principes d'architecture

- **Angular standalone components** — pas de NgModules
- **Lazy loading** — chaque portail est un chunk séparé
- **Signals** — état réactif (AuthService, BookingStore, TenantContextService)
- **Guards fonctionnels** — `CanActivateFn` (pas de classes)
- **Intercepteurs fonctionnels** — `HttpInterceptorFn`
- **Design system** — composants `htl-*` partagés
- **Mocks propres** — `environment.onboardingMock`, données mock dans services
- **Isolation stricte** — jamais de routes `/app` dans `/platform-admin` et vice-versa
