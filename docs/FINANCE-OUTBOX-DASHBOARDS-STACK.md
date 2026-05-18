# Finance + strict outbox + Grafana + full Docker stack

Ce lot apporte quatre blocs majeurs :

1. **Outbox transactionnelle plus stricte** pour les notifications avec logique de claim batch et `FOR UPDATE SKIP LOCKED`.
2. **Module `finance-management`** pour commencer la comptabilité générale au-dessus du module billing.
3. **Dashboards Grafana fournis** et provisioning automatique des datasources.
4. **Docker Compose complet** avec app, PostgreSQL et stack d'observabilité.

## 1. Outbox stricte notifications

Ajouts principaux :
- `ClaimNotificationOutboxBatchPort`
- `MarkNotificationOutboxDeadLetterPort`
- `StrictOutboxClaimingNotificationDispatcher`
- méthodes de repository avec `FOR UPDATE SKIP LOCKED`

Objectif : éviter que plusieurs workers concurrents traitent le même message outbox.

## 2. Module finance-management

Nouveau module Maven : `finance-management`

Cas d'usage initiaux :
- gestion du plan comptable (`general_ledger_account`)
- gestion des périodes comptables (`accounting_period`)
- génération d'une balance (`trial balance`) depuis les écritures en partie double produites par `billing-management`

Endpoints ajoutés :
- `POST /api/finance/ledger-accounts`
- `GET /api/finance/ledger-accounts`
- `POST /api/finance/periods`
- `GET /api/finance/periods`
- `GET /api/finance/trial-balance?fromDate=YYYY-MM-DD&toDate=YYYY-MM-DD`

## 3. Dashboards Grafana

Fichiers fournis :
- `docker/grafana/dashboards/hotel-platform-tenant-kpis.json`
- `docker/grafana/dashboards/hotel-platform-logs-traces.json`
- provisioning Grafana : datasources + dashboards

## 4. Docker Compose complet

Fichier : `docker/docker-compose.full-stack.yml`

Services couverts :
- `postgres`
- `hotel-platform-app`
- `otel-collector`
- `prometheus`
- `grafana`
- `loki`
- `tempo`
- `promtail`

## 5. Remarques

- Le Dockerfile suppose un JAR déjà packagé dans `hotel-boot-app/target/`.
- La compilation Maven n'a pas été vérifiée ici.
- Le module finance est un socle initial : il prépare l'évolution vers grand livre, clôture, rapprochement bancaire et reporting légal.
