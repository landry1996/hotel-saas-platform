# OTA Channel Manager — Distribution Management

## Vue d'ensemble

`distribution-management` est désormais un **vrai socle de channel manager** multi-tenant,
extensible, fondé sur l'architecture hexagonale. Il orchestre la synchronisation d'inventaire,
la synchronisation des tarifs, l'import de réservations externes, le tracking des commissions
et la vérification de parité tarifaire — sans dépendre de credentials OTA réels (adapters simulés,
remplaçables par de vrais appels HTTP).

---

## Architecture générale

```
ChannelSyncController
        │
        ▼
Use Cases (ports/in)
  InventorySyncUseCase
  RateSyncUseCase
  ImportExternalReservationUseCase
  CommissionTrackingUseCase
  RateParityCheckUseCase
        │
        ▼
Application Services
  InventorySyncService      → RoomLookupUseCase + RoomAvailabilityUseCase (inventory-management)
  RateSyncService           → PricingQueryUseCase (pricing-management)
  ReservationImportService  → ChannelAdapterRegistry + events Spring
  CommissionTrackingService → LoadChannelRatePlanPort
  RateParityCheckService    → PricingQueryUseCase + events Spring
        │
        ▼
ChannelConnectivityPort (out) ← ChannelAdapterRegistry
  BookingComChannelAdapter  (providerCode = "BOOKING_COM")
  ExpediaChannelAdapter     (providerCode = "EXPEDIA")
  AirbnbChannelAdapter      (providerCode = "AIRBNB")
        │
        ▼
JPA Adapters
  DistributionSyncJpaAdapter   → ExternalReservationJpaRepository
  CommissionJpaAdapter         → CommissionEntryJpaRepository
  RateParityAlertJpaAdapter    → RateParityAlertJpaRepository
```

---

## Nouvelles entités du domaine

| Modèle | Rôle |
|--------|------|
| `ExternalReservation` | Réservation importée depuis un canal OTA |
| `CommissionEntry` | Entrée de commission calculée par réservation |
| `RateParityAlert` | Alerte levée quand l'écart de tarif dépasse 5% |
| `SyncStatus` | Enum : PENDING / IN_PROGRESS / SUCCESS / FAILED / PARTIAL |
| `ExternalReservationStatus` | Enum : NEW / IMPORTED / DUPLICATE / REJECTED |
| `CommissionStatus` | Enum : PENDING / CONFIRMED / INVOICED / PAID |

---

## Domain Events

| Event | Publié par | Description |
|-------|------------|-------------|
| `ExternalReservationImportedEvent` | `ReservationImportService` | Chaque réservation nouvellement importée |
| `RateParityAlertRaisedEvent` | `RateParityCheckService` | Chaque violation de parité tarifaire |

Les événements sont publiés via `ApplicationEventPublisher` Spring — ils peuvent être consommés
par n'importe quel `@EventListener` dans d'autres modules (billing, notification, etc.).

---

## ChannelConnectivityPort — contrat d'adaptateur

```java
public interface ChannelConnectivityPort {
    String providerCode();  // clé de routage dans le registry
    SyncResultDto pushInventory(List<InventoryAvailabilityDto> availability);
    SyncResultDto pushRates(List<ChannelRateDto> rates);
    List<ExternalReservationDto> pullReservations(OffsetDateTime since);
}
```

Le `ChannelAdapterRegistry` injecte tous les `ChannelConnectivityPort` présents dans le contexte
Spring et les indexe par `providerCode()`. Les services résolvent l'adaptateur à partir du champ
`DistributionChannel.externalCode` (= providerCode du canal).

### Ajouter un nouvel OTA

1. Créer `XyzChannelAdapter implements ChannelConnectivityPort` avec `providerCode() = "XYZ"`
2. Annoter `@Component`
3. Créer le channel en DB avec `external_code = 'XYZ'`
4. Aucune autre modification requise

---

## Logique métier clé

### Inventory Sync
- Récupère toutes les chambres via `RoomLookupUseCase`
- Pour chaque date de la plage demandée, vérifie la disponibilité via `RoomAvailabilityUseCase`
- Agrège le compte par roomType+date
- Pousse vers l'adaptateur du canal concerné
- Retourne un `SyncResultDto` avec statut PARTIAL si certaines chambres ont échoué

### Rate Sync
- Pour chaque date, récupère le tarif effectif via `PricingQueryUseCase.getEffectiveRate`
- Construit les `ChannelRateDto` avec le montant `Money.amount()`
- Pousse vers l'adaptateur

### Reservation Import (idempotent)
- Pull depuis l'adaptateur (fenêtre = 7 derniers jours)
- Pour chaque réservation, vérifie si `externalRef` existe déjà en DB
- N'importe que les nouvelles → garantit l'idempotence
- Publie `ExternalReservationImportedEvent`

### Commission Tracking
- Utilise le premier `ChannelRatePlan` actif pour obtenir le `commissionRate`
- Calcule `commissionAmount = baseAmount × commissionRate`
- Période de facturation = mois courant au format `YYYY-MM`

### Rate Parity Check (seuil 5%)
- Compare `ChannelRatePlan.rate` vs `PricingQueryUseCase.getEffectiveRate` pour chaque date
- Si `|channelRate - refRate| / refRate > 5%` → crée un `RateParityAlert`
- Publie `RateParityAlertRaisedEvent`

---

## API REST

### Endpoints existants (inchangés)

```
POST   /api/distribution/channels                    → créer un canal
GET    /api/distribution/channels                    → lister les canaux
PATCH  /api/distribution/channels/{id}/active        → activer/désactiver
POST   /api/distribution/rate-plans                  → créer un rate plan
GET    /api/distribution/channels/{id}/rate-plans    → lister les rate plans
```

### Nouveaux endpoints

```
POST  /api/distribution/channels/{id}/sync/inventory
      Body: { "channelId": "...", "from": "2026-05-01", "to": "2026-05-31" }
      → SyncResultDto

POST  /api/distribution/channels/{id}/sync/rates
      Body: { "channelId": "...", "roomTypeId": "...", "from": "...", "to": "...", "currency": "EUR" }
      → SyncResultDto

POST  /api/distribution/channels/{id}/reservations/import
      → List<ExternalReservationDto>  (201)

GET   /api/distribution/channels/{id}/reservations
      → List<ExternalReservationDto>

POST  /api/distribution/channels/{id}/commissions?externalRef=&baseAmount=&currency=
      → CommissionEntryDto  (201)

GET   /api/distribution/channels/{id}/commissions
      → List<CommissionEntryDto>

POST  /api/distribution/channels/{id}/parity-check?roomTypeId=&from=&to=&currency=
      → List<RateParityAlertDto>

GET   /api/distribution/channels/{id}/parity-alerts
      → List<RateParityAlertDto>
```

---

## Base de données (V8 — tenant-template)

Migration : `db/tenant-template/V8__tenant_distribution_channel_manager.sql`

Nouvelles tables (scoped au schéma tenant) :

| Table | Description |
|-------|-------------|
| `distribution_channel` | Canaux de distribution (existait déjà via DDL validate) |
| `channel_rate_plan` | Plans tarifaires par canal/roomType |
| `external_reservation` | Réservations importées depuis les OTA |
| `commission_entry` | Suivi des commissions OTA |
| `rate_parity_alert` | Alertes de parité tarifaire |

---

## Intégrations cross-module

| Module | Usage |
|--------|-------|
| `inventory-management` | `RoomLookupUseCase`, `RoomAvailabilityUseCase` — pour l'inventory sync |
| `pricing-management` | `PricingQueryUseCase.getEffectiveRate` — pour le rate sync et la parité |
| `booking-management` | Dépendance Maven existante (réservations internes) |
| (futur) `billing-management` | `ExternalReservationImportedEvent` → créer une facture commission |
| (futur) `notification-management` | `RateParityAlertRaisedEvent` → alerter le revenue manager |

---

## Fichiers créés / modifiés

### Nouveaux fichiers — `distribution-management`

**Domain**
- `domain/model/SyncStatus.java`
- `domain/model/ExternalReservationStatus.java`
- `domain/model/CommissionStatus.java`
- `domain/model/ExternalReservation.java`
- `domain/model/CommissionEntry.java`
- `domain/model/RateParityAlert.java`
- `domain/event/ExternalReservationImportedEvent.java`
- `domain/event/RateParityAlertRaisedEvent.java`

**Ports (input)**
- `domain/port/in/InventorySyncUseCase.java`
- `domain/port/in/RateSyncUseCase.java`
- `domain/port/in/ImportExternalReservationUseCase.java`
- `domain/port/in/CommissionTrackingUseCase.java`
- `domain/port/in/RateParityCheckUseCase.java`

**Ports (output)**
- `domain/port/out/ChannelConnectivityPort.java`
- `domain/port/out/SaveExternalReservationPort.java`
- `domain/port/out/LoadExternalReservationPort.java`
- `domain/port/out/SaveCommissionEntryPort.java`
- `domain/port/out/LoadCommissionEntryPort.java`
- `domain/port/out/SaveRateParityAlertPort.java`
- `domain/port/out/LoadRateParityAlertPort.java`

**Application**
- `application/dto/SyncResultDto.java`
- `application/dto/InventoryAvailabilityDto.java`
- `application/dto/ChannelRateDto.java`
- `application/dto/ExternalReservationDto.java`
- `application/dto/CommissionEntryDto.java`
- `application/dto/RateParityAlertDto.java`
- `application/command/TriggerInventorySyncCommand.java`
- `application/command/TriggerRateSyncCommand.java`
- `application/service/InventorySyncService.java`
- `application/service/RateSyncService.java`
- `application/service/ReservationImportService.java`
- `application/service/CommissionTrackingService.java`
- `application/service/RateParityCheckService.java`

**Infrastructure — Channel adapters**
- `infrastructure/channel/ChannelAdapterRegistry.java`
- `infrastructure/channel/BookingComChannelAdapter.java`
- `infrastructure/channel/ExpediaChannelAdapter.java`
- `infrastructure/channel/AirbnbChannelAdapter.java`

**Infrastructure — Persistence**
- `infrastructure/persistence/entity/ExternalReservationJpaEntity.java`
- `infrastructure/persistence/entity/CommissionEntryJpaEntity.java`
- `infrastructure/persistence/entity/RateParityAlertJpaEntity.java`
- `infrastructure/persistence/repository/ExternalReservationJpaRepository.java`
- `infrastructure/persistence/repository/CommissionEntryJpaRepository.java`
- `infrastructure/persistence/repository/RateParityAlertJpaRepository.java`
- `infrastructure/persistence/DistributionSyncJpaAdapter.java`
- `infrastructure/persistence/CommissionJpaAdapter.java`
- `infrastructure/persistence/RateParityAlertJpaAdapter.java`

**Infrastructure — Web**
- `infrastructure/web/ChannelSyncController.java`

### Nouveaux fichiers — `tenant-provisioning`
- `db/tenant-template/V8__tenant_distribution_channel_manager.sql`

---

## Prochaines étapes pour aller en production

1. **Booking.com** : remplacer le body de `BookingComChannelAdapter` par les appels HTTP réels
   à l'API Availability / Rate / Reservations (Connectivity API v3)
2. **Expedia** : implémenter EPS (Expedia Partner Solutions) Rapid API
3. **Airbnb** : implémenter Airbnb API v2 / iCal feed selon le niveau de partenariat
4. **Scheduler** : ajouter un `@Scheduled` dans `hotel-boot-app` qui déclenche l'inventory sync
   toutes les heures pour tous les canaux actifs
5. **Billing bridge** : consommer `ExternalReservationImportedEvent` dans `billing-management`
   pour créer automatiquement une facture de commission
