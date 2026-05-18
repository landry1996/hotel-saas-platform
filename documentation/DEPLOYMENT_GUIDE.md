# Deployment Guide

---

## Prerequisites

| Tool | Minimum version |
|------|----------------|
| Java (JDK) | 21 |
| Maven | 3.9 |
| Docker or Podman | Any recent version |
| PostgreSQL | 17 (provided via Docker) |

> **Important:** Set `JAVA_HOME` to your JDK 21 installation before running any Maven command.

---

## Environment profiles

Spring Boot profile selection controls which database URL and observability endpoints are used.

| Profile | When to use | DB host |
|---------|-------------|---------|
| *(default)* | Local dev — app runs on host, DB in Docker | `localhost:5433` |
| `local` | Same as default + log files + OTel to localhost | `localhost:5433` |
| `docker` | App runs inside a container | `postgres:5432` |

The `secret` profile is **always included automatically** (via `spring.profiles.include: secret` in `application.yml`) — it loads `application-secret.yml` which holds credentials.

---

## Configuration & secrets

All secrets are configured in `hotel-boot-app/src/main/resources/application-secret.yml`. In production, **never hardcode values** — use environment variables instead.

```yaml
# application-secret.yml uses environment variable substitution:
hotelplatform:
  security:
    jwt:
      secret: ${JWT_SECRET}          # Required — use a 64+ char random string

spring:
  datasource:
    username: ${POSTGRES_USER:hotel}
    password: ${POSTGRES_PASSWORD:hotel}
  mail:
    host: ${MAIL_HOST}
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}

  notifications:
    sms:
      account-sid: ${TWILIO_ACCOUNT_SID}
      auth-token:  ${TWILIO_AUTH_TOKEN}
      from-number: ${TWILIO_FROM_NUMBER}
    whatsapp:
      access-token:    ${WHATSAPP_ACCESS_TOKEN}
      phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID}
```

### Required environment variables (production)

| Variable | Description |
|----------|-------------|
| `JWT_SECRET` | JWT signing secret — minimum 64 characters |
| `POSTGRES_USER` | PostgreSQL username |
| `POSTGRES_PASSWORD` | PostgreSQL password |
| `SPRING_DATASOURCE_URL` | Full JDBC URL (overrides default) |
| `MAIL_HOST` | SMTP host (e.g., `smtp.sendgrid.net`) |
| `MAIL_USERNAME` | SMTP username |
| `MAIL_PASSWORD` | SMTP password |
| `TWILIO_ACCOUNT_SID` | Twilio Account SID |
| `TWILIO_AUTH_TOKEN` | Twilio Auth Token |
| `TWILIO_FROM_NUMBER` | Twilio sender number (E.164 format) |
| `WHATSAPP_ACCESS_TOKEN` | Meta WhatsApp API access token |
| `WHATSAPP_PHONE_NUMBER_ID` | Meta WhatsApp Phone Number ID |
| `OTEL_EXPORTER_ENDPOINT` | OpenTelemetry collector endpoint |

---

## Docker images

### Build the application image

```bash
# From the project root
podman build -t hotel-saas-platform -f docker/Dockerfile .
```

The Dockerfile uses a **two-stage build**:
1. `maven:3.9-eclipse-temurin-21` — compiles and packages the JAR
2. `eclipse-temurin:21-jre-jammy` — minimal runtime image

### Image entry point

```
java -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -jar app.jar
```

`UseContainerSupport` ensures the JVM respects Docker memory limits. `MaxRAMPercentage=75` allows the JVM to use up to 75% of the container's allocated memory.

---

## Docker Compose stacks

### Stack 1 — PostgreSQL only (minimal)

```bash
podman compose -f docker/docker-compose.yml up -d
```

Starts only PostgreSQL 17 on port `5433`. Use this when running the app locally via Maven.

### Stack 2 — Full stack (app + DB + observability)

```bash
podman compose -f docker/docker-compose.full-stack.yml up -d
```

Starts all services:

| Service | Port | Description |
|---------|------|-------------|
| `hotel-platform-app` | 8080 | The application |
| `postgres` | 5433 | PostgreSQL 17 |
| `otel-collector` | 4317/4318 | OpenTelemetry collector |
| `tempo` | 3200 | Distributed tracing |
| `prometheus` | 9090 | Metrics |
| `loki` | 3100 | Log aggregation |
| `promtail` | — | Log shipper |
| `grafana` | 3000 | Dashboards |

The application starts with `SPRING_PROFILES_ACTIVE=docker`.

### Stack 3 — Observability only (app runs on host)

```bash
podman compose -f docker/docker-compose.observability.yml up -d
```

Starts the observability stack + PostgreSQL. The application runs locally via Maven. Promtail tails `../logs/` to collect application log files.

---

## Startup sequence & health checks

The application performs these steps at startup:

1. **Flyway migration** — applies any pending SQL migrations to the `platform` schema
2. **Hibernate validation** — validates JPA entities against the schema
3. **Tenant context initialization** — loads active tenants from `platform.tenants`
4. **Application ready** — Spring Boot publishes `ApplicationReadyEvent`

Health check endpoint (used by Docker):

```
GET /actuator/health
```

Expected response when healthy:

```json
{ "status": "UP" }
```

Docker Compose health check configuration:

```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 60s
```

---

## Database setup

### PostgreSQL 17 (Docker)

The Docker Compose stack creates the database automatically. For a manual setup:

```sql
CREATE DATABASE hotel_saas;
CREATE USER hotel WITH PASSWORD 'hotel';
GRANT ALL PRIVILEGES ON DATABASE hotel_saas TO hotel;
```

### Flyway migrations

Platform schema migrations run automatically at application startup. They are located in:

```
tenant-provisioning/src/main/resources/db/platform/
├── V1__platform_core.sql           # Tenants, users, audit
├── V2__platform_iam_base.sql       # IAM base tables
├── V3__iam_enterprise.sql          # Enterprise roles & permissions
├── V4__iam_permissions_sessions.sql
├── V5__resource_permissions.sql
├── V6__platform_subscription_feature_flags.sql
├── V7__platform_hotel_group.sql
├── V8__seed_dev_data.sql           # Dev data (royal-palm, sunset-mauritius)
```

Tenant schema migrations (the `htl_<code>` schemas) are applied on-demand by `TenantSchemaMigrationService` when a new tenant is provisioned — not at application startup.

### Adding a new migration

Create the next file in sequence:

```
V9__your_description.sql
```

Flyway enforces sequential ordering. Never edit an existing migration that has already been applied.

---

## Exposed actuator endpoints

```
/actuator/health      → Application health
/actuator/info        → Build info
/actuator/metrics     → Micrometer metrics
/actuator/prometheus  → Prometheus scrape endpoint
```

---

## Production checklist

Before going to production:

- [ ] Set `JWT_SECRET` to a cryptographically random string (64+ chars)
- [ ] Set `POSTGRES_PASSWORD` to a strong password
- [ ] Disable `spring.flyway.baseline-on-migrate` if not migrating an existing DB
- [ ] Set `hotelplatform.notifications.email.enabled=true` with real SMTP credentials
- [ ] Set `hotelplatform.notifications.sms.enabled=true` with Twilio credentials
- [ ] Point `OTEL_EXPORTER_ENDPOINT` to your production OTel collector
- [ ] Set `management.tracing.sampling.probability=0.1` (reduce from 100% for prod)
- [ ] Ensure `application-secret.yml` is NOT committed to git (`.gitignore` already covers this)
- [ ] Configure a reverse proxy (Nginx/Traefik) in front of port 8080
- [ ] Set up PostgreSQL backups
