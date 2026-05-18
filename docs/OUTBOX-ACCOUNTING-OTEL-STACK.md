# Outbox, comptabilité en partie double, OpenTelemetry et stack locale

Ce lot ajoute quatre axes importants :

1. **Outbox notifications + retry** dans `notification-management`
2. **Écritures comptables en partie double** dans `billing-management`
3. **Tracing OpenTelemetry avec tags tenant** dans `technical-foundation`
4. **Stack locale Docker Compose** dans `docker/` pour Prometheus, Grafana, Loki et Tempo

## Notifications outbox
- `NotificationOutboxMessage`
- `NotificationOutboxStatus`
- scheduler `NotificationOutboxDispatchScheduler`
- stratégie `NotificationRetryStrategy`
- implémentation `ExponentialBackoffNotificationRetryStrategy`

## Comptabilité
- `AccountingJournalEntry`
- `AccountingEntryLine`
- stratégies de posting pour `Invoice`, `Payment`, `Refund`
- listener `AccountingBillingDomainListener`

## Observabilité
- `OpenTelemetryProperties`
- `OpenTelemetryTenantSpanEnricher`
- tags `tenant.code` et `request.id`

## Docker local
Lancer :
```bash
cd docker
docker compose -f docker-compose.observability.yml up -d
```

Grafana : `http://localhost:3000`
Prometheus : `http://localhost:9090`
Tempo : `http://localhost:3200`
Loki : `http://localhost:3100`
