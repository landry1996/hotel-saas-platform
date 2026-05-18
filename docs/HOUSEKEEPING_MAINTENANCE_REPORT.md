# Housekeeping & Maintenance Intelligent — Module Report

## Vue d'ensemble

`housekeeping-management` implémente le cycle de vie complet des opérations chambre :
- **Housekeeping tasks** : création, affectation, démarrage, complétion
- **Inspection checklist** : grille de contrôle qualité post-nettoyage
- **Maintenance requests** : signalement, affectation, résolution
- **Room readiness** : état courant de préparation par chambre
- **IoT hooks** : point d'entrée propre pour alertes capteurs (remplaçable)
- **Intégration booking** : checkout → TURNOVER task automatique

---

## Cycle de vie d'une chambre

```
Checkout (event)
    │
    ▼
RoomReadiness: DIRTY
HousekeepingTask: TURNOVER / PENDING
RoomStatus: CLEANING (inventory)
    │
    ▼ assignTask / startTask
RoomReadiness: CLEANING
HousekeepingTask: IN_PROGRESS
    │
    ▼ completeTask
RoomReadiness: INSPECTING
HousekeepingTask: DONE
    │
    ▼ submitInspection → PASSED
RoomReadiness: READY
RoomStatus: AVAILABLE (inventory)
Event: RoomReadyEvent
    │
    ▼ submitInspection → FAILED
→ nouvelle tâche de nettoyage créée manuellement

Maintenance CRITICAL
    │
    ▼ createRequest
RoomStatus: MAINTENANCE (inventory)
RoomReadiness: BLOCKED
    │
    ▼ resolveRequest(markRoomAvailable=true)
RoomStatus: AVAILABLE
```

---

## Architecture

```
HousekeepingController + MaintenanceController
        │
        ▼
Ports/In (domain/port/in)
  CreateHousekeepingTaskUseCase   AssignHousekeepingTaskUseCase
  StartHousekeepingTaskUseCase    CompleteHousekeepingTaskUseCase
  HousekeepingQueryUseCase        SubmitInspectionUseCase
  CreateMaintenanceRequestUseCase AssignMaintenanceRequestUseCase
  ResolveMaintenanceRequestUseCase MaintenanceQueryUseCase
  RoomReadinessUseCase            IoTAlertHookUseCase
        │
        ▼
Application Services
  HousekeepingTaskService  → SaveHousekeepingTaskPort + LoadHousekeepingTaskPort
  InspectionService        → UpdateRoomStatusUseCase (inventory)
  MaintenanceService       → UpdateRoomStatusUseCase (inventory)
  RoomReadinessService     → UpdateRoomStatusUseCase (inventory)
  IoTAlertHookService      → CreateMaintenanceRequestUseCase
        │
        ▼
JPA Adapters / Repositories / Entities (4 agrégats)
        │
        ▼
BookingEventListener → GuestCheckedOutEvent → auto-TURNOVER
```

---

## Intégration inter-modules

| Module consommé         | Interface utilisée              | Usage                                      |
|-------------------------|---------------------------------|--------------------------------------------|
| `inventory-management`  | `UpdateRoomStatusUseCase`       | Synchronise RoomStatus après chaque transition |
| `booking-management`    | `BookingQueryUseCase`           | Résolution roomId depuis reservationId     |
| `booking-management`    | `GuestCheckedOutEvent`          | Déclenchement automatique tâche TURNOVER   |
| `staff-management`      | `StaffQueryUseCase`             | Disponible pour affectation future         |

---

## Domaine

### Enums

| Enum | Valeurs |
|------|---------|
| `TaskType` | CLEANING, DEEP_CLEANING, TURNOVER, INSPECTION, SETUP |
| `TaskStatus` | PENDING, ASSIGNED, IN_PROGRESS, DONE, CANCELLED, BLOCKED |
| `TaskPriority` | LOW, NORMAL, HIGH, URGENT |
| `MaintenanceType` | PLUMBING, ELECTRICAL, HVAC, FURNITURE, APPLIANCE, STRUCTURAL, OTHER |
| `MaintenancePriority` | LOW, NORMAL, HIGH, CRITICAL |
| `MaintenanceStatus` | OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, DEFERRED |
| `ReadinessStatus` | DIRTY, CLEANING, INSPECTING, READY, OUT_OF_ORDER, BLOCKED |
| `InspectionStatus` | PENDING, PASSED, FAILED |

### Agrégats

**`HousekeepingTask`** — tâche de ménage assignée à un HOUSEKEEPER  
**`InspectionChecklist`** — grille de contrôle avec items `ChecklistItem(code, description, passed, note)`  
**`MaintenanceRequest`** — demande d'intervention avec `iotAlertRef` (hook IoT)  
**`RoomReadiness`** — état courant par chambre (PK = roomId, upsert)

### Événements domaine

| Événement | Déclencheur |
|-----------|-------------|
| `HousekeepingTaskCreatedEvent` | `createTask` |
| `HousekeepingTaskCompletedEvent` | `completeTask` |
| `MaintenanceRequestCreatedEvent` | `createRequest` |
| `RoomReadyEvent` | `submitInspection` → PASSED |

---

## Endpoints REST

### `/api/housekeeping`

| Méthode | Chemin | Description |
|---------|--------|-------------|
| `POST` | `/tasks` | Créer une tâche |
| `POST` | `/tasks/{id}/assign?staffId=` | Affecter à un agent |
| `POST` | `/tasks/{id}/start` | Démarrer |
| `POST` | `/tasks/{id}/complete?notes=` | Compléter |
| `GET` | `/tasks/{id}` | Détail tâche |
| `GET` | `/tasks/room/{roomId}` | Tâches par chambre |
| `GET` | `/tasks/staff/{staffId}` | Tâches par agent |
| `GET` | `/tasks/status/{status}` | Tâches par statut |
| `POST` | `/inspections` | Soumettre une grille d'inspection |
| `GET` | `/inspections/task/{taskId}` | Inspection par tâche |
| `GET` | `/readiness/{roomId}` | Readiness courante |
| `GET` | `/readiness/status/{status}` | Chambres par readiness |
| `POST` | `/readiness/{roomId}/mark-blocked?reason=` | Bloquer une chambre |

### `/api/maintenance`

| Méthode | Chemin | Description |
|---------|--------|-------------|
| `POST` | `/` | Créer une demande |
| `POST` | `/{id}/assign?technicianId=` | Affecter technicien |
| `POST` | `/{id}/resolve` | Résoudre |
| `GET` | `/{id}` | Détail |
| `GET` | `/room/{roomId}` | Par chambre |
| `GET` | `/status/{status}` | Par statut |
| `POST` | `/iot-alert` | Hook IoT → maintenance auto |

---

## Hook IoT

Le endpoint `POST /api/maintenance/iot-alert` accepte :

```json
{
  "roomId": "...",
  "reportedByStaffId": "...",
  "alertType": "HVAC",
  "severity": "HIGH",
  "message": "Temperature sensor out of range",
  "sensorRef": "SENSOR-HVAC-204"
}
```

`IoTAlertHookService` convertit l'alerte en `MaintenanceRequest` avec `iotAlertRef = sensorRef`.

**Pour brancher un vrai adaptateur IoT :**
1. Implémenter `IoTAlertHookUseCase`
2. Marquer `@Primary` ou utiliser `@ConditionalOnProperty`
3. Zero changement dans les services, ports, ni contrôleurs

---

## Schéma de base de données

Migration : `V10__tenant_housekeeping_maintenance.sql`

| Table | Clé | Colonnes clés |
|-------|-----|---------------|
| `housekeeping_task` | id (PK) | room_id, task_type, status, assigned_staff_id |
| `inspection_checklist` | id (PK) | task_id, inspector_id, status |
| `inspection_checklist_item` | — | checklist_id (FK), code, description, passed |
| `maintenance_request` | id (PK) | room_id, maintenance_type, priority, status, iot_alert_ref |
| `room_readiness` | room_id (PK) | readiness_status, last_task_id, last_inspection_id |

---

## Fichiers créés (70 sources Java)

```
housekeeping-management/
└── src/main/java/com/toltect/hotelplatform/housekeeping/
    ├── domain/
    │   ├── model/   TaskType, TaskStatus, TaskPriority,
    │   │            MaintenanceType, MaintenancePriority, MaintenanceStatus,
    │   │            ReadinessStatus, InspectionStatus,
    │   │            HousekeepingTask, ChecklistItem, InspectionChecklist,
    │   │            MaintenanceRequest, RoomReadiness
    │   ├── event/   HousekeepingTaskCreatedEvent, HousekeepingTaskCompletedEvent,
    │   │            MaintenanceRequestCreatedEvent, RoomReadyEvent
    │   └── port/
    │       ├── in/  12 use cases
    │       └── out/ 8 ports
    ├── application/
    │   ├── command/ CreateHousekeepingTaskCommand, AssignTaskCommand,
    │   │            CompleteTaskCommand, SubmitInspectionCommand,
    │   │            CreateMaintenanceRequestCommand, ResolveMaintenanceRequestCommand
    │   ├── dto/     HousekeepingTaskDto, ChecklistItemDto, InspectionChecklistDto,
    │   │            MaintenanceRequestDto, RoomReadinessDto, IoTAlertDto
    │   └── service/ HousekeepingTaskService, InspectionService,
    │                MaintenanceService, RoomReadinessService, IoTAlertHookService
    └── infrastructure/
        ├── persistence/
        │   ├── entity/      ChecklistItemEmbeddable, HousekeepingTaskJpaEntity,
        │   │                InspectionChecklistJpaEntity, MaintenanceRequestJpaEntity,
        │   │                RoomReadinessJpaEntity
        │   ├── repository/  4 Spring Data repositories
        │   └── *JpaAdapter  HousekeepingTaskJpaAdapter, InspectionJpaAdapter,
        │                    MaintenanceJpaAdapter, RoomReadinessJpaAdapter
        ├── web/             HousekeepingController, MaintenanceController
        └── messaging/       BookingEventListener

tenant-provisioning/db/tenant-template/
└── V10__tenant_housekeeping_maintenance.sql
```

---

## Build

```
[INFO] housekeeping-management ............................ SUCCESS [4.623 s]
[INFO] BUILD SUCCESS  (24 modules)
```

70 fichiers source compilés, 0 erreur.
