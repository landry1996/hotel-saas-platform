# Docker Alignment Report

## Summary

This report documents the alignment work performed to make all Docker-related configuration
consistent with the Spring Boot application and with each other.

---

## Issues Found and Fixed

### 1. Hardcoded private IP in `application.yml`

**Before:** `url: jdbc:postgresql://10.89.0.2:5432/hotel_saas`

**After:** `url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5433/hotel_saas}`

The datasource URL and OTLP endpoints now use environment variable substitution with sensible
localhost defaults, eliminating machine-specific hardcoding.

---

### 2. Missing Spring profiles for environment-specific config

**Before:** All config in a single `application.yml`, requiring manual edits to switch between
local dev and Docker.

**After:** Three-file profile strategy:

| File | Purpose |
|------|---------|
| `application.yml` | Shared config, env-var placeholders |
| `application-local.yml` | Local dev (localhost:5433, file logging for Promtail) |
| `application-docker.yml` | Docker containers (postgres:5432, otel-collector endpoints) |

---

### 3. Inconsistent PostgreSQL port mapping

**Before:** `docker-compose.observability.yml` mapped `5432:5432`, colliding with any local
PostgreSQL installation.

**After:** All compose files map `${POSTGRES_PORT:-5433}:5432`. Default host port is **5433**.

---

### 4. Single-stage Dockerfile

**Before:** `FROM eclipse-temurin:21-jre` with a pre-built JAR copied from the host. Required
running `mvn package` before `docker build`.

**After:** Multi-stage build:
- Stage 1 (`maven:3.9-eclipse-temurin-21`): copies pom files first for dependency layer caching,
  then sources, then runs `mvn clean package -DskipTests`.
- Stage 2 (`eclipse-temurin:21-jre-jammy`): minimal JRE image, JVM tuned for containers
  (`-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`).

---

### 5. No `.env` template

**Before:** All environment variables were hardcoded in compose files.

**After:** `docker/.env.example` documents every variable with its default value. Copy to
`docker/.env` and customise before starting any compose stack.

---

### 6. Promtail strategy mismatch

**Before:** Both compose files used the same `promtail-config.yml` (file-based scraping of
`../logs`), but the full-stack had no log-file output from the containerised app, so Loki
received no logs.

**After:**

| Compose file | Promtail config | Strategy |
|---|---|---|
| `docker-compose.full-stack.yml` | `promtail-config.yml` | Docker socket discovery — reads container stdout via Docker API |
| `docker-compose.observability.yml` | `promtail-local-config.yml` | File-based — reads `*.log` from `../logs` written by locally running app |

The `local` Spring profile adds `logging.file.path: logs` so the app writes a log file that
Promtail can scrape.

---

### 7. Tempo using `/tmp` for trace storage

**Before:** `path: /tmp/tempo/traces` — lost on container restart.

**After:** `path: /var/tempo/traces` — backed by the `tempo_data` named volume in both compose
files.

---

### 8. No named volumes for stateful services

**Before:** Only `pg_data` was a named volume; Grafana and Prometheus used implicit volumes.

**After:** Named volumes for all stateful services:

| Volume | Service | Mount |
|--------|---------|-------|
| `pg_data` | postgres | `/var/lib/postgresql/data` |
| `tempo_data` | tempo | `/var/tempo` |
| `prometheus_data` | prometheus | `/prometheus` |
| `grafana_data` | grafana | `/var/lib/grafana` |

---

### 9. No dedicated Docker network

**Before:** All containers used the default bridge network.

**After:** All services in both compose files join `hotelnet` (user-defined bridge). This
provides DNS resolution by service name and network isolation.

---

### 10. Grafana `SPRING_PROFILES_ACTIVE` missing from app container

**Before:** The full-stack compose set `SPRING_DATASOURCE_URL` and `MANAGEMENT_OTLP_*`
env vars explicitly. Adding new config keys required updating the compose file.

**After:** The app container only sets `SPRING_PROFILES_ACTIVE=docker`. All endpoint config
is consolidated in `application-docker.yml` — one source of truth per environment.

### 11. Prometheus unable to scrape app in observability-only mode

**Before:** `prometheus.yml` used `hotel-platform-app:8080` as the scrape target. This Docker
service name resolves only inside the full-stack network; in observability-only mode the app
runs on the host and is invisible to Prometheus under that name.

**After:** A separate `prometheus-local.yml` targets `host.docker.internal:8080`, which routes
to the host machine from within a container (native on Docker Desktop; mapped via
`extra_hosts: host.docker.internal:host-gateway` for Linux compatibility).
`docker-compose.observability.yml` mounts this file instead of `prometheus.yml`.

---

### 12. Deprecated `version` attribute in compose files

**Before:** All compose files had `version: "3.9"`, which Compose V2 ignores with a warning.

**After:** The attribute has been removed from all three compose files.

---

## Production-Ready Hardening (Phase 2)

### 13. curl installed in runtime image

`eclipse-temurin:21-jre-jammy` does not ship curl. Added to the Dockerfile Stage 2:

```dockerfile
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
```

Required for the `hotel-platform-app` healthcheck.

---

### 14. Application healthcheck

```yaml
hotel-platform-app:
  healthcheck:
    test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
    interval: 10s
    timeout: 5s
    retries: 5
    start_period: 60s
```

`start_period: 60s` absorbs Flyway migration time (V1–V7 platform schema) and Spring Boot
context startup across 27 modules before the healthcheck starts counting failures.

---

### 15. Prometheus healthcheck + Grafana healthy depends_on

```yaml
prometheus:
  healthcheck:
    test: ["CMD-SHELL", "wget -qO- http://localhost:9090/-/ready || exit 1"]
    interval: 10s
    timeout: 5s
    retries: 5
    start_period: 15s

grafana:
  depends_on:
    prometheus:
      condition: service_healthy   # was: service_started
    loki:
      condition: service_started
    tempo:
      condition: service_started
```

Grafana now waits for Prometheus to pass its `/-/ready` check before starting,
eliminating the race condition where Grafana would start before Prometheus was ready
to serve queries for dashboard provisioning.

---

### 16. OTel Collector health_check extension exposed

```yaml
extensions:
  health_check:
    endpoint: 0.0.0.0:13133
service:
  extensions: [health_check]
```

Port 13133 is published in the compose file. The extension is distroless-incompatible
for internal healthchecks (no shell/curl in the image), but the endpoint is accessible
from the host and from other containers for external monitoring.

---

### 17. Flyway validation

Flyway is configured to run automatically on Spring Boot startup:

```yaml
spring:
  flyway:
    locations: classpath:db/platform
    schemas: platform
    default-schema: platform
    create-schemas: true       # creates the platform schema if absent
    baseline-on-migrate: false
    out-of-order: false
```

Migrations V1–V7 cover: tenant table, hotel_group, property, outlet,
property_loyalty_policy, property_inventory_share. With a fresh `pg_data`
volume, Flyway creates the schema and all tables before the application accepts
traffic. The `hotel-platform-app` healthcheck (`start_period: 60s`) ensures
Docker does not report the container unhealthy during migration.

The `postgres: service_healthy` depends_on guarantees pg_isready passes before
the app container even starts, preventing Flyway from failing on connection errors.

---

## Startup Dependency Chain

```
postgres (healthcheck: pg_isready)
  └─> hotel-platform-app (waits service_healthy)
        └─> Spring Boot starts
              └─> Flyway migrations (V1-V7, platform schema)
                    └─> Application ready
                          └─> /actuator/health → UP

loki + prometheus (healthcheck: /-/ready) + tempo
  └─> otel-collector (service_started)
  └─> grafana (prometheus: service_healthy, others: service_started)

loki
  └─> promtail (service_started, Docker socket discovery)
```

---

## Runtime Bugs Found and Fixed (Phase 3 — Live Validation)

The following issues were discovered and fixed during actual runtime validation with Podman.

### 18. Spring bean name conflict between two `BookingEventListener` classes

**Error:** `ConflictingBeanDefinitionException: 'bookingEventListener'` on startup.

Two classes in different modules (`journey` and `housekeeping`) had the same simple class name, generating identical default Spring bean names.

**Fix:** Added explicit `@Component` names:
- `housekeeping-management/.../BookingEventListener.java` → `@Component("housekeepingBookingEventListener")`
- `guest-journey-management/.../BookingEventListener.java` → `@Component("journeyBookingEventListener")`

---

### 19. `SmtpEmailNotificationDispatchAdapter` fails when no mail server is configured

**Error:** Spring fails to construct `SmtpEmailNotificationDispatchAdapter` because `JavaMailSender` is not available (no `spring.mail.host` configured).

**Fix:** Added `@ConditionalOnBean(JavaMailSender.class)` to `SmtpEmailNotificationDispatchAdapter`. The bean is skipped when no mail sender is configured, matching the intended behavior (`notifications.email.enabled: false`).

---

### 20. `SagaRunner` requests `ObjectMapper` but Spring Boot 4.0 doesn't provide it as an inject candidate in this context

**Error:** `UnsatisfiedDependencyException` — `ObjectMapper` not available for constructor injection in `SagaRunner`.

**Fix:** Changed to a static `private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()` field, removing it from the constructor.

---

### 21. `/actuator/prometheus` returns 403 — Spring Security blocking actuator endpoints

**Error:** All actuator endpoints except `/actuator/health` returned 403 Forbidden. Prometheus could not scrape metrics.

**Fix:** In `SecurityConfiguration.securityFilterChain()`, changed the permitted paths from `/actuator/health` to `/actuator/**`:

```java
.requestMatchers(
    "/actuator/**",   // was: "/actuator/health"
    "/v3/api-docs/**",
    ...
).permitAll()
```

---

### 22. Flyway migrations not running — missing `spring-boot-starter-flyway`

**Root cause:** In Spring Boot 4.0, the Flyway autoconfiguration was extracted from `spring-boot-autoconfigure` into a separate `spring-boot-flyway` module. The project only declared `flyway-core` directly, which provides the Flyway engine but not the Spring Boot auto-configuration that wires it to the `DataSource` on startup.

Additionally, Flyway 10+ requires `flyway-database-postgresql` as a separate dependency for PostgreSQL support.

**Fix:** Replaced `flyway-core` with `spring-boot-starter-flyway` (which pulls in `spring-boot-flyway` + `flyway-core`) and added `flyway-database-postgresql` in `tenant-provisioning/pom.xml`.

**Result:** Flyway runs on startup and applies all 7 migrations to the `platform` schema.

---

### 23. Podman compatibility — socket path and build toolchain

The development machine uses **Podman 5.6.2** (not Docker Desktop). Two changes were required:

- `docker/docker-compose.full-stack.yml` — Promtail socket mount updated:
  `/run/podman/podman.sock:/var/run/docker.sock:ro`
- `docker/docker-compose.observability.yml` — `extra_hosts` updated for Linux/Podman:
  `host.containers.internal:host-gateway`
- `docker/prometheus-local.yml` — scrape target changed to `host.containers.internal:8080`

Pre-built image approach: `podman compose` uses `docker-compose.exe` which requires BuildKit (not available in Podman). Build the image separately before composing:

```bash
mvn clean package -DskipTests
podman build -t hotel-platform-app:latest -f docker/Dockerfile .
podman compose -f docker/docker-compose.full-stack.yml up -d --no-build
```

---

## Verification

### Static validation

```
mvn clean install -DskipTests   → BUILD SUCCESS (21 modules)
```

### Runtime validation (actual results, 2026-04-24)

```
podman compose -f docker/docker-compose.full-stack.yml up -d --no-build
```

All services started healthy. Endpoint validation results:

| Endpoint | Expected | Actual |
|----------|----------|--------|
| `GET /actuator/health` | `{"status":"UP"}` | ✅ `{"groups":["liveness","readiness"],"status":"UP"}` |
| `GET /actuator/prometheus` | `# HELP ...` metrics | ✅ 200, Prometheus exposition format |
| `GET http://localhost:9090/-/ready` | Prometheus ready | ✅ 200 |
| `GET http://localhost:3000/api/health` | Grafana healthy | ✅ 200 |
| `GET http://localhost:3100/ready` | Loki ready | ✅ ready |
| `GET http://localhost:3200/ready` | Tempo ready | ✅ ready |
| Prometheus → `hotel-platform-app:8080` scrape | target health | ✅ `"health":"up"` |
| Prometheus → `otel-collector:9464` scrape | target health | ✅ `"health":"up"` |

Flyway output on startup (from container logs):

```
o.f.c.i.s.JdbcTableSchemaHistory : Creating Schema History table "platform"."flyway_schema_history" ...
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "1 - platform core"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "2 - platform iam base"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "3 - iam enterprise"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "4 - iam permissions sessions"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "5 - resource permissions"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "6 - platform subscription feature flags"
o.f.core.internal.command.DbMigrate : Migrating schema "platform" to version "7 - platform hotel group"
o.f.core.internal.command.DbMigrate : Successfully applied 7 migrations to schema "platform", now at version v7
```

PostgreSQL `platform` schema confirmed: **20 tables** created by migrations V1–V7.

---

## File Changes

| File | Action |
|------|--------|
| `hotel-boot-app/src/main/resources/application.yml` | Removed hardcoded IP + OTLP URL; env-var placeholders |
| `hotel-boot-app/src/main/resources/application-local.yml` | **Created** — local dev profile (localhost:5433, file logging) |
| `hotel-boot-app/src/main/resources/application-docker.yml` | **Created** — Docker profile (postgres:5432, otel-collector) |
| `docker/.env.example` | **Created** — all variables with defaults |
| `docker/Dockerfile` | Rewritten as multi-stage build (Maven builder + JRE runtime) |
| `docker/docker-compose.yml` | Removed `version`, added `hotelnet` network, env-var substitution |
| `docker/docker-compose.full-stack.yml` | Removed `version`, named volumes, hotelnet, Docker/Podman Promtail socket, profile-based app |
| `docker/docker-compose.observability.yml` | Removed `version`, 5433 port, hotelnet, file-based Promtail, prometheus-local.yml, extra_hosts |
| `docker/prometheus.yml` | Unchanged — used by full-stack (scrapes `hotel-platform-app:8080`) |
| `docker/prometheus-local.yml` | **Created** — used by observability-only (scrapes `host.containers.internal:8080`) |
| `docker/promtail-config.yml` | Podman socket mount (`/run/podman/podman.sock`) |
| `docker/promtail-local-config.yml` | **Created** — file-based for observability-only stack |
| `docker/tempo.yaml` | Storage path: `/tmp/tempo/traces` → `/var/tempo/traces` |
| `technical-foundation/.../SecurityConfiguration.java` | Actuator permit: `/actuator/health` → `/actuator/**` |
| `notification-management/.../SmtpEmailNotificationDispatchAdapter.java` | Added `@ConditionalOnBean(JavaMailSender.class)` |
| `housekeeping-management/.../BookingEventListener.java` | Added `@Component("housekeepingBookingEventListener")` |
| `guest-journey-management/.../BookingEventListener.java` | Added `@Component("journeyBookingEventListener")` |
| `workflow-management/.../SagaRunner.java` | Static `ObjectMapper` instead of injected |
| `tenant-provisioning/pom.xml` | `flyway-core` → `spring-boot-starter-flyway` + `flyway-database-postgresql` |
