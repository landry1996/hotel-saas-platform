# Observability Guide

---

## Overview

Hotel SaaS Platform implements the **three pillars of observability**:

| Pillar | Tool | What it captures |
|--------|------|-----------------|
| **Metrics** | Prometheus + Grafana | Request rates, latencies, JVM stats, business metrics |
| **Traces** | OpenTelemetry → Tempo | End-to-end request tracing across layers |
| **Logs** | Loki + Promtail + Grafana | Structured application logs with tenant correlation |

All three are correlated via a `traceId` that flows through logs, metrics exemplars, and traces simultaneously.

---

## Starting the observability stack

```bash
# Full stack (app + observability)
podman compose -f docker/docker-compose.full-stack.yml up -d

# Observability only (when running app locally)
podman compose -f docker/docker-compose.observability.yml up -d
```

| Service | URL | Credentials |
|---------|-----|-------------|
| Grafana | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | — |
| Tempo | http://localhost:3200 | — |
| Loki | http://localhost:3100 | — |

---

## Metrics (Prometheus)

### Collection architecture

```
Application (Micrometer)
    → /actuator/prometheus
        → Prometheus scrapes every 15s
            → Grafana queries Prometheus
```

### Available metrics

The application exposes metrics via Spring Boot Actuator + Micrometer. Key metric groups:

**HTTP metrics**
```
http_server_requests_seconds_count      # Request count by URI, method, status
http_server_requests_seconds_sum        # Total latency
http_server_requests_seconds_max        # Max latency (per scrape interval)
```

**JVM metrics**
```
jvm_memory_used_bytes                   # Heap / non-heap usage
jvm_gc_pause_seconds                    # GC pauses
jvm_threads_live_threads                # Active thread count
process_cpu_usage                       # CPU usage
```

**Custom application metrics**
```
hotel_tenant_requests_total             # Request count per tenant
hotel_tenant_active_sessions            # Active sessions per tenant
```

**Database connection pool**
```
hikaricp_connections_active
hikaricp_connections_idle
hikaricp_connections_timeout_total
```

### Low-cardinality URI normalization

To prevent cardinality explosion (one time-series per UUID), URIs are normalized:

```yaml
hotelplatform:
  observability:
    low-cardinality-uri-patterns:
      - /api/bookings/**
      - /api/billing/**
      - /api/notifications/**
```

`/api/bookings/123e4567-e89b-...` becomes `/api/bookings/**` in the `uri` label.

### Querying Prometheus

Open http://localhost:9090 and try:

```promql
# Request rate per endpoint (5 min window)
rate(http_server_requests_seconds_count[5m])

# 95th percentile latency
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))

# Error rate (5xx responses)
rate(http_server_requests_seconds_count{status=~"5.."}[5m])

# Requests per tenant
rate(hotel_tenant_requests_total[5m])
```

---

## Traces (OpenTelemetry + Tempo)

### Collection architecture

```
Application (OpenTelemetry SDK)
    → OTLP HTTP (port 4318)
        → OTel Collector
            → Tempo (storage)
                → Grafana (visualization)
```

### Trace sampling

Sampling is configured at 100% for development:

```yaml
management:
  tracing:
    sampling:
      probability: 1.0    # 100% — reduce to 0.1 in production
```

### What is traced automatically

Spring Boot auto-instruments:
- Incoming HTTP requests (start and end of each API call)
- Spring Data JPA / JDBC queries
- `@Async` method executions
- `@Scheduled` task executions
- Spring ApplicationEvent dispatch

Each span includes:
- `tenant_code` — the active tenant
- `tenant_schema` — the PostgreSQL schema
- `request_id` — unique per request

### Viewing traces in Grafana

1. Open http://localhost:3000
2. Navigate to **Explore**
3. Select data source **Tempo**
4. Search by `traceId` (found in log lines) or by service name `hotel-platform`
5. Click a trace to see the full waterfall

### Correlating traces with logs

Each log line includes `traceId` and `spanId`:

```
INFO  [tenant=royal-palm] [traceId=abc123] [spanId=def456] Reservation created: RES-001
```

In Grafana, you can jump from a log line directly to the corresponding trace.

---

## Logs (Loki + Promtail)

### Collection architecture

**When running in Docker:**
```
Application stdout
    → Docker/Podman container logs
        → Promtail (reads container logs)
            → Loki (storage)
                → Grafana (query)
```

**When running locally (via Maven):**
```
Application → logs/ directory (file appender)
    → Promtail (tails ../logs/*.log)
        → Loki
            → Grafana
```

### Log format

Every log line is structured with MDC context:

```
LEVEL [tenant=royal-palm] [schema=htl_royal_palm] [request=req-uuid] Message
```

MDC fields are populated by `TenantResolutionFilter` at the start of each request:

| MDC key | Value |
|---------|-------|
| `tenant_code` | `royal-palm` |
| `tenant_schema` | `htl_royal_palm` |
| `request_id` | UUID per request |

### Querying logs in Grafana (LogQL)

Open **Explore** → select **Loki** data source:

```logql
# All logs for a specific tenant
{service="hotel-platform"} |= "tenant=royal-palm"

# Error logs only
{service="hotel-platform"} | json | level = "ERROR"

# Logs for a specific trace
{service="hotel-platform"} |= "traceId=abc123def456"

# Slow SQL queries
{service="hotel-platform"} |= "Hibernate" |= "ms"

# Notification dispatch logs
{service="hotel-platform"} |= "NotificationOutbox"
```

---

## Grafana dashboards

Grafana is pre-configured with data source connections to Prometheus, Loki, and Tempo.

### Suggested dashboards to import

From the Grafana dashboard library (grafana.com/dashboards):

| Dashboard | ID | What it shows |
|-----------|----|---------------|
| Spring Boot Statistics | 12900 | JVM, HTTP, DB pool |
| JVM Micrometer | 4701 | Detailed JVM memory/GC |
| PostgreSQL | 9628 | DB performance |

### Creating a tenant-aware dashboard

To monitor per-tenant activity:

1. Add a Prometheus variable: `label_values(hotel_tenant_requests_total, tenant_code)`
2. Use `$tenant_code` in all panel queries
3. Add panels for: request rate, error rate, active sessions, notification queue depth

---

## OTel Collector configuration

The collector (`docker/otel-collector-config.yaml`) receives signals from the application and routes them:

```yaml
receivers:
  otlp:
    protocols:
      grpc: { endpoint: 0.0.0.0:4317 }
      http: { endpoint: 0.0.0.0:4318 }

exporters:
  otlp/tempo:        # traces → Tempo
  prometheusremotewrite:  # metrics → Prometheus
  loki:              # logs → Loki

service:
  pipelines:
    traces:   { receivers: [otlp], exporters: [otlp/tempo] }
    metrics:  { receivers: [otlp], exporters: [prometheusremotewrite] }
    logs:     { receivers: [otlp], exporters: [loki] }
```

---

## Outbox monitoring

The notification outbox runs every 15 seconds, processing batches of 25 entries. Monitor it via:

```logql
# Outbox polling logs
{service="hotel-platform"} |= "OutboxPoller"

# Failed dispatches
{service="hotel-platform"} |= "dispatch failed"
```

Prometheus metric to watch:

```promql
# Outbox entries awaiting dispatch
hotel_notification_outbox_pending_total
```

---

## Production recommendations

| Setting | Dev | Production |
|---------|-----|-----------|
| Trace sampling | 100% | 10% (`probability: 0.1`) |
| Log level | DEBUG/INFO | WARN (reduce noise) |
| Metrics retention | Default | 30–90 days |
| Trace retention | Default | 7 days |
| Alerting | None | Set up Grafana Alerting rules |

### Key alerts to configure

- HTTP 5xx rate > 1% for 5 minutes
- P99 latency > 2 seconds for 5 minutes
- Outbox pending count > 500 for 10 minutes
- JVM heap usage > 85%
- PostgreSQL connection pool exhausted
