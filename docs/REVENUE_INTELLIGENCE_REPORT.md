# Revenue Intelligence Engine — Module Report

## Vue d'ensemble

`revenue-intelligence-management` est le moteur de revenue management du hotel-saas-platform.
Il produit des **prévisions de demande** et des **recommandations de prix** par type de chambre,
fondées sur des règles explicites et auditables — sans ML simulé ni logique cachée.

Le design est prévu pour être remplacé par un vrai modèle ML en ne swappant que les engines,
sans toucher aux ports, services ni couche HTTP.

---

## Architecture

```
RevenueIntelligenceController  (infrastructure/web)
        │
        ▼
Ports/In (domain/port/in)
  GenerateDemandForecastUseCase
  RecommendRoomPriceUseCase
  RevenueIntelligenceUseCase
        │
        ▼
Application Services
  DemandForecastService      → DemandForecastEngine
  PriceRecommendationService → YieldCalculationEngine + PriceElasticityEstimator
  RevenueIntelligenceQueryService
        │
        ▼
Engines (application/engine)
  DemandForecastEngine       → RoomLookupUseCase + RoomAvailabilityUseCase + BookingQueryUseCase
  YieldCalculationEngine     → logique pure (règles tarifaires)
  PriceElasticityEstimator   → heuristique pickup-rate (≥10 points) ou industrie (-1.5)
        │
        ▼
Ports/Out (domain/port/out)
  SaveDemandForecastPort / LoadDemandForecastPort
  SaveRevenueRecommendationPort / LoadRevenueRecommendationPort
        │
        ▼
JPA Adapters (infrastructure/persistence)
  DemandForecastJpaAdapter
  RevenueRecommendationJpaAdapter
```

---

## Dépendances inter-modules

| Module consommé       | Port utilisé                        | Usage                              |
|-----------------------|-------------------------------------|------------------------------------|
| `inventory-management` | `RoomLookupUseCase`                | Lister toutes les chambres         |
| `inventory-management` | `RoomAvailabilityUseCase`          | Taux d'occupation réel par date    |
| `booking-management`   | `BookingQueryUseCase`              | Réservations confirmées par date   |
| `pricing-management`   | `PricingQueryUseCase`              | Tarif de base du type de chambre   |

---

## Moteur de Prévision de Demande

### `DemandForecastEngine`

Calcule le taux d'occupation réel pour un type de chambre à une date donnée :

```
occupancyRate = (totalRooms − availableRooms) / totalRooms
```

Les chambres disponibles sont interrogées chambre par chambre via `RoomAvailabilityUseCase`.
Les réservations CONFIRMED/CHECKED_IN actives sur la date sont comptées séparément.

### Niveaux de demande (`DemandLevel`)

| Niveau   | Seuil d'occupation | Multiplicateur |
|----------|--------------------|----------------|
| `LOW`    | < 40 %             | × 0.80         |
| `MEDIUM` | 40 – 70 %          | × 1.00         |
| `HIGH`   | 70 – 85 %          | × 1.20         |
| `PEAK`   | > 85 %             | × 1.50         |

### Facteur lead-time

Ajustement du multiplicateur final selon la distance à la date cible :

| Horizon         | Facteur |
|-----------------|---------|
| > 90 jours      | × 0.95 (early-bird)    |
| > 30 jours      | × 0.98 (avance)        |
| < 7 jours       | × 1.10 (court préavis) |
| < 3 jours       | × 1.15 (last-minute)   |
| Sinon           | × 1.00 (standard)      |

Le multiplicateur final = `demandMultiplier × leadTimeFactor`, plafonné à 4 décimales.

---

## Moteur de Yield (`YieldCalculationEngine`)

```
recommendedRate = baseRate × demandMultiplier × leadTimeAdjustment
```

Chaque recommandation inclut un champ `rationale` lisible par l'humain, par exemple :

> Demand: HIGH (78% occupancy, T+5 days). Demand ×1.20, Lead-time short lead (+10%) ×1.10 → Final ×1.3200

---

## Estimateur d'Élasticité-Prix (`PriceElasticityEstimator`)

Deux régimes selon le nombre de points de données disponibles :

| Régime                     | Condition      | Méthode                                 |
|----------------------------|----------------|-----------------------------------------|
| `INDUSTRY_STANDARD_PLACEHOLDER` | < 10 points | Coefficient -1.5 (hôtellerie standard) |
| `PICKUP_RATE_HEURISTIC`    | ≥ 10 points    | `−1.5 × (1 + CV)` où CV = σ/μ des taux |

La confiance maximale via heuristique est plafonnée à 0.75 (75 %).

Ces labels sont intentionnellement explicites pour signaler à tout développeur
la nature provisoire et remplaçable de la logique.

---

## Endpoints REST

Base URL : `/api/revenue`

| Méthode | Chemin                              | Description                                      |
|---------|-------------------------------------|--------------------------------------------------|
| `POST`  | `/forecasts`                        | Générer des prévisions sur une fenêtre           |
| `GET`   | `/forecasts/{roomTypeId}?from=&to=` | Lister les prévisions enregistrées               |
| `POST`  | `/recommendations`                  | Recommander un prix pour une date                |
| `POST`  | `/recommendations/range`            | Recommander sur une plage de dates               |
| `GET`   | `/recommendations/{roomTypeId}?from=&to=` | Lister les recommandations enregistrées    |
| `GET`   | `/elasticity/{roomTypeId}`          | Estimer l'élasticité-prix                        |
| `GET`   | `/yield-summary/{roomTypeId}?date=&currency=` | Résumé yield complet pour une date      |

### Exemple — Générer des prévisions

```http
POST /api/revenue/forecasts
Content-Type: application/json
X-Tenant-Code: royal-palm

{
  "roomTypeId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "windowDays": 30,
  "currency": "EUR"
}
```

### Exemple — Recommander un prix

```http
POST /api/revenue/recommendations
Content-Type: application/json
X-Tenant-Code: royal-palm

{
  "roomTypeId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "targetDate": "2026-05-15",
  "currency": "EUR"
}
```

Réponse :
```json
{
  "id": "...",
  "roomTypeId": "3fa85f64-...",
  "targetDate": "2026-05-15",
  "baseRate": 150.00,
  "recommendedRate": 180.00,
  "yieldMultiplier": 1.2000,
  "demandLevel": "HIGH",
  "predictedOccupancyRate": 0.78,
  "rationale": "Demand: HIGH (78% occupancy, T+24 days). Demand ×1.20, Lead-time standard ×1.00 → Final ×1.2000",
  "status": "PENDING",
  "generatedAt": "2026-04-21T12:00:00Z"
}
```

---

## Schéma de base de données

Migration : `V9__tenant_revenue_intelligence.sql` (tenant-template)

### `demand_forecast`

| Colonne                   | Type             | Description                     |
|---------------------------|------------------|---------------------------------|
| `id`                      | UUID (PK)        |                                 |
| `room_type_id`            | UUID             | Clé vers le type de chambre     |
| `forecast_date`           | DATE             | Date prévue                     |
| `window_from` / `window_to` | DATE           | Fenêtre de calcul               |
| `predicted_occupancy_rate`| DOUBLE PRECISION | Taux d'occupation prédit        |
| `demand_level`            | VARCHAR(10)      | LOW/MEDIUM/HIGH/PEAK            |
| `confirmed_bookings`      | INT              | Réservations confirmées sur date|
| `total_rooms`             | INT              | Total chambres du type          |
| `lead_time_factor`        | DOUBLE PRECISION | Facteur d'ajustement lead-time  |
| `generated_at`            | TIMESTAMPTZ      |                                 |
| `created_at`              | TIMESTAMPTZ      |                                 |

Index : `idx_df_room_type_date (room_type_id, forecast_date)`

### `revenue_recommendation`

| Colonne                    | Type            | Description                     |
|----------------------------|-----------------|---------------------------------|
| `id`                       | UUID (PK)       |                                 |
| `room_type_id`             | UUID            | Clé vers le type de chambre     |
| `target_date`              | DATE            | Date cible de la recommandation |
| `base_rate`                | NUMERIC(10,2)   | Tarif de base                   |
| `recommended_rate`         | NUMERIC(10,2)   | Tarif recommandé                |
| `yield_multiplier`         | NUMERIC(8,4)    | Multiplicateur final            |
| `demand_level`             | VARCHAR(10)     | Niveau de demande               |
| `predicted_occupancy_rate` | DOUBLE PRECISION| Taux prédit                     |
| `rationale`                | VARCHAR(500)    | Explication lisible             |
| `status`                   | VARCHAR(20)     | PENDING / APPLIED / REJECTED    |
| `generated_at`             | TIMESTAMPTZ     |                                 |
| `created_at`               | TIMESTAMPTZ     |                                 |

Index : `idx_rr_room_type_date (room_type_id, target_date)`

---

## Multi-tenancy

Le module s'intègre nativement dans le modèle multi-tenant :

- Les tables `demand_forecast` et `revenue_recommendation` sont créées dans chaque schéma `htl_<code>`
- Le contexte tenant est propagé automatiquement par `TenantContextHolder` via le header `X-Tenant-Code`
- Aucun filtre tenant explicite dans le code — Hibernate route via `search_path` PostgreSQL

---

## Design pour remplacement ML

La séparation engine / service / port est intentionnelle :

```
interface GenerateDemandForecastUseCase → DemandForecastService → DemandForecastEngine
```

Pour brancher un modèle ML externe :

1. Créer `MlDemandForecastEngine` implémentant la même interface interne
2. Remplacer `DemandForecastEngine` par injection Spring (`@Primary` ou `@ConditionalOnProperty`)
3. Zero changement dans `DemandForecastService`, les ports, ni la couche HTTP

L'estimateur d'élasticité suit le même pattern : remplacer `PriceElasticityEstimator`
par un client appelant un service de régression externe.

---

## Fichiers créés

```
revenue-intelligence-management/
└── src/main/java/com/toltect/hotelplatform/revenue/
    ├── domain/
    │   ├── model/
    │   │   ├── ForecastWindow.java
    │   │   ├── DemandLevel.java
    │   │   ├── RecommendationStatus.java
    │   │   ├── DemandForecast.java
    │   │   ├── RevenueRecommendation.java
    │   │   └── PriceElasticityProfile.java
    │   └── port/
    │       ├── in/  GenerateDemandForecastUseCase, RecommendRoomPriceUseCase, RevenueIntelligenceUseCase
    │       └── out/ SaveDemandForecastPort, LoadDemandForecastPort,
    │                SaveRevenueRecommendationPort, LoadRevenueRecommendationPort
    ├── application/
    │   ├── command/  GenerateForecastCommand, RequestPriceRecommendationCommand
    │   ├── dto/      ForecastWindowDto, DemandForecastDto, RevenueRecommendationDto,
    │   │             PriceElasticityDto, YieldSummaryDto
    │   ├── engine/   DemandForecastEngine, YieldCalculationEngine, PriceElasticityEstimator
    │   └── service/  DemandForecastService, PriceRecommendationService, RevenueIntelligenceQueryService
    └── infrastructure/
        ├── persistence/
        │   ├── entity/      DemandForecastJpaEntity, RevenueRecommendationJpaEntity
        │   ├── repository/  DemandForecastJpaRepository, RevenueRecommendationJpaRepository
        │   ├── DemandForecastJpaAdapter.java
        │   └── RevenueRecommendationJpaAdapter.java
        └── web/
            └── RevenueIntelligenceController.java

tenant-provisioning/src/main/resources/db/tenant-template/
└── V9__tenant_revenue_intelligence.sql
```

---

## Build

```
[INFO] revenue-intelligence-management ............ SUCCESS [3.344 s]
[INFO] BUILD SUCCESS
```

33 fichiers source compilés, 0 erreur, 0 warning.
