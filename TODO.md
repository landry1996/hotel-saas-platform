# HotelSaaS Platform — Restructuration Frontend 4 Portails

> **Ne pas supprimer ce fichier.** Il est la référence principale du suivi d'implémentation.
> Mettre à jour les statuts au fur et à mesure.

---

## Légende statuts

| Symbole | Signification |
|---------|---------------|
| `⬜ TODO` | À faire |
| `🔄 IN_PROGRESS` | En cours |
| `✅ DONE` | Terminé |

---

## Phase 1 — Analyse & Initialisation

| Statut | Tâche |
|--------|-------|
| ✅ DONE | Analyse complète de la structure frontend existante |
| ✅ DONE | Création de ce fichier TODO.md |
| ⬜ TODO | `docs/FRONTEND_ARCHITECTURE.md` — documentation architecture |

---

## Phase 2 — Core : Auth, Guards, Services

### AuthService (`core/auth/auth.service.ts`)
| Statut | Tâche |
|--------|-------|
| ✅ DONE | Ajouter signal `isPlatformAdmin` (check ROLE_PLATFORM_* dans JWT) |
| ✅ DONE | Ajouter signal `isTenantStaff` |
| ✅ DONE | Mettre à jour `logout()` — redirection par rôle |

### Guards (`core/guards/`)
| Statut | Tâche | Fichier |
|--------|-------|---------|
| ✅ DONE | `TenantGuard` — protège `/app/*` (auth + NOT platform admin) | `tenant.guard.ts` |
| ✅ DONE | `PlatformAdminGuard` — protège `/platform-admin/*` | `platform-admin.guard.ts` |
| ✅ DONE | `GuestGuard` — protège `/guest/*` (portail client) | `guest.guard.ts` |

### Services
| Statut | Tâche | Fichier |
|--------|-------|---------|
| ✅ DONE | `TenantContextService` — résolution subdomain + fallback `?tenant=` | `core/services/tenant-context.service.ts` |
| ⬜ TODO | `DemoRequestService` | `core/services/demo-request.service.ts` |
| ⬜ TODO | `PlatformAdminService` | `core/services/platform-admin.service.ts` |
| ⬜ TODO | `HotelPublicService` | `core/services/hotel-public.service.ts` |
| ⬜ TODO | `GuestBookingService` | `core/services/guest-booking.service.ts` |
| ⬜ TODO | `SupportAccessService` | `core/services/support-access.service.ts` |

---

## Phase 3 — Espace Public (`/`, `/signup`, `/demo-request`, `/login`, `/platform-admin/login`)

| Statut | Tâche | Route | Fichier |
|--------|-------|-------|---------|
| ✅ DONE | LandingPageComponent (existant) | `/` | `features/landing/` |
| ✅ DONE | OnboardingComponent = SignupWizard (existant) | `/signup` | `features/onboarding/` |
| ✅ DONE | LoginComponent = TenantLogin (existant, redirect par rôle) | `/login` | `features/auth/login/` |
| ✅ DONE | DemoRequestComponent | `/demo-request` | `features/public/demo-request/` |
| ✅ DONE | PlatformAdminLoginComponent | `/platform-admin/login` | `features/platform-admin/login/` |
| ✅ DONE | Fix CTAs landing page (`goToDemo()`, liens corrects) | | `features/landing/landing.component.ts` |

---

## Phase 4 — Espace Tenant Back-Office (`/app/*`)

### Layout
| Statut | Tâche | Fichier |
|--------|-------|---------|
| ✅ DONE | Mettre à jour sidebar — routes `/app/*` + nouveaux items | `layout/sidebar/sidebar.component.ts` |
| ✅ DONE | Ajouter section Settings dans sidebar | `layout/sidebar/sidebar.component.html` |

### Pages existantes (re-routées vers `/app/*`)
| Statut | Tâche | Route |
|--------|-------|-------|
| ✅ DONE | DashboardComponent | `/app/dashboard` |
| ✅ DONE | BookingsComponent | `/app/bookings` |
| ✅ DONE | GuestsComponent | `/app/guests` |
| ✅ DONE | RoomsComponent | `/app/rooms` |

### Nouvelles pages
| Statut | Tâche | Route | Fichier |
|--------|-------|-------|---------|
| ✅ DONE | BillingComponent | `/app/billing` | `features/tenant/billing/` |
| ✅ DONE | StaffComponent | `/app/staff` | `features/tenant/staff/` |
| ✅ DONE | SettingsComponent | `/app/settings` | `features/tenant/settings/` |
| ✅ DONE | BrandingSettingsComponent | `/app/settings/branding` | `features/tenant/settings/branding/` |
| ✅ DONE | DomainsSettingsComponent | `/app/settings/domains` | `features/tenant/settings/domains/` |
| ✅ DONE | TenantSupportAccessComponent | `/app/support-access` | `features/tenant/support-access/` |

---

## Phase 5 — Espace Platform Admin (`/platform-admin/*`)

| Statut | Tâche | Route | Fichier |
|--------|-------|-------|---------|
| ✅ DONE | PlatformAdminShellComponent (layout + sidebar) | wrapper | `features/platform-admin/shell/` |
| ✅ DONE | PlatformAdminDashboardComponent | `/platform-admin/dashboard` | `features/platform-admin/dashboard/` |
| ✅ DONE | TenantListComponent | `/platform-admin/tenants` | `features/platform-admin/tenants/` |
| ✅ DONE | TenantDetailComponent | `/platform-admin/tenants/:tenantId` | `features/platform-admin/tenants/` |
| ✅ DONE | PlatformAdminBillingComponent | `/platform-admin/billing` | `features/platform-admin/billing/` |
| ✅ DONE | SecurityAuditComponent | `/platform-admin/security` | `features/platform-admin/security/` |
| ✅ DONE | PlatformAdminSupportAccessComponent | `/platform-admin/support-access` | `features/platform-admin/support-access/` |

---

## Phase 6 — Espace Hôtel Public (`/hotel/*`)

| Statut | Tâche | Route | Fichier |
|--------|-------|-------|---------|
| ✅ DONE | HotelPublicShellComponent (branding tenant, nav) | wrapper | `features/hotel-public/shell/` |
| ✅ DONE | HotelPublicHomeComponent | `/hotel` | `features/hotel-public/home/` |
| ✅ DONE | HotelRoomsComponent | `/hotel/rooms` | `features/hotel-public/rooms/` |
| ✅ DONE | HotelRoomDetailComponent | `/hotel/rooms/:roomTypeId` | `features/hotel-public/rooms/` |
| ✅ DONE | HotelBookingComponent | `/hotel/booking` | `features/hotel-public/booking/` |
| ✅ DONE | BookingConfirmationComponent | `/hotel/booking/confirmation` | `features/hotel-public/booking/confirmation/` |

---

## Phase 7 — Espace Client Final (`/guest/*`)

| Statut | Tâche | Route | Fichier |
|--------|-------|-------|---------|
| ✅ DONE | GuestLoginComponent | `/guest/login` | `features/guest/login/` |
| ✅ DONE | GuestRegisterComponent | `/guest/register` | `features/guest/register/` |
| ✅ DONE | GuestPortalComponent | `/guest/portal` | `features/guest/portal/` |
| ✅ DONE | GuestBookingsComponent | `/guest/bookings` | `features/guest/bookings/` |
| ✅ DONE | GuestCheckInComponent | `/guest/check-in` | `features/guest/check-in/` |
| ✅ DONE | GuestConciergeComponent | `/guest/concierge` | `features/guest/concierge/` |
| ✅ DONE | GuestInvoicesComponent | `/guest/invoices` | `features/guest/invoices/` |

---

## Phase 8 — Routing (`app.routes.ts`)

| Statut | Tâche |
|--------|-------|
| ✅ DONE | Routes publiques (`/`, `/signup`, `/demo-request`, `/login`, `/platform-admin/login`) |
| ✅ DONE | Routes tenant `/app/*` avec `TenantGuard` |
| ✅ DONE | Routes platform-admin `/platform-admin/*` avec `PlatformAdminGuard` |
| ✅ DONE | Routes hotel public `/hotel/*` (accès libre) |
| ✅ DONE | Routes guest `/guest/*` avec `GuestGuard` |
| ✅ DONE | Redirects de compatibilité (`/dashboard` → `/app/dashboard`, etc.) |
| ✅ DONE | `login.component.ts` — redirect post-login par rôle |

---

## Phase 9 — Documentation

| Statut | Tâche | Fichier |
|--------|-------|---------|
| ✅ DONE | `docs/FRONTEND_ARCHITECTURE.md` — 4 portails, routing, guards, tenant resolution | |

---

## Phase 10 — Validation Build

| Statut | Vérification | Résultat attendu |
|--------|--------------|-----------------|
| ✅ DONE | `ng build` → 0 erreurs | ✅ |
| ⬜ TODO | `/` → LandingPageComponent | landing premium |
| ⬜ TODO | `/signup` → OnboardingComponent (wizard 5 étapes) | wizard opérationnel |
| ⬜ TODO | `/demo-request` → DemoRequestComponent | formulaire démo |
| ⬜ TODO | `/login` → LoginComponent (tenant) | redirect `/app/dashboard` |
| ⬜ TODO | `/platform-admin/login` → PlatformAdminLoginComponent | redirect `/platform-admin/dashboard` |
| ⬜ TODO | `/app/dashboard` → protégé TenantGuard | dashboard tenant |
| ⬜ TODO | `/app/billing` → protégé TenantGuard | page billing |
| ⬜ TODO | `/app/settings/branding` → protégé TenantGuard | settings branding |
| ⬜ TODO | `/platform-admin/dashboard` → protégé PlatformAdminGuard | dashboard admin |
| ⬜ TODO | `/platform-admin/tenants` → protégé PlatformAdminGuard | liste hôtels |
| ⬜ TODO | `/hotel` → HotelPublicHome (branding tenant) | site hôtel |
| ⬜ TODO | `/hotel/rooms` → HotelRoomsComponent | chambres |
| ⬜ TODO | `/hotel/booking` → HotelBookingComponent | réservation |
| ⬜ TODO | `/guest/login` → GuestLoginComponent | connexion client |
| ⬜ TODO | `/guest/portal` → protégé GuestGuard | portail client |

---

## Backlog — Améliorations futures

| Priorité | Tâche |
|----------|-------|
| HIGH | Brancher `/hotel` et `/guest` sur branding réel du tenant (API) |
| HIGH | Implémenter DemoRequestService → POST backend |
| HIGH | Implémenter PlatformAdminService → vrais appels API |
| HIGH | Implémenter GuestBookingService → réservation en ligne réelle |
| MED  | Résolution tenant via subdomain (TenantContextService production) |
| MED  | Pages `/app/billing`, `/app/staff` → données réelles |
| MED  | Settings branding → PUT API (logo, couleurs) |
| LOW  | Internationalisation (fr/en) |
| LOW  | PWA pour portail guest |

---

## Next Step — Reprise après interruption

```
Reprendre à la phase indiquée par le dernier statut IN_PROGRESS.
Si aucun IN_PROGRESS → vérifier la première tâche ⬜ TODO.
Lancer ng build après chaque phase pour valider.
```

**Commande de validation :**
```bash
cd hotel-frontend
npx ng build --configuration=development 2>&1 | tail -20
```

**Ports de test :**
- Frontend dev : http://localhost:4200
- API backend  : http://localhost:8080
- Swagger      : http://localhost:8080/swagger-ui.html
