# Build and Run Guide

## Prerequisites

- **Java 21** (or later). Verify: `java -version` must show 21+
- **Apache Maven 3.9+**. Verify: `mvn -version`
- **PostgreSQL 16+** (for runtime and integration tests)
- **Docker** (optional, for Testcontainers integration tests and the full observability stack)

### Setting JAVA_HOME

The project requires Java 21. If Maven uses a different JDK by default, set `JAVA_HOME`:

```bash
# Linux/macOS
export JAVA_HOME=/path/to/jdk-21

# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Windows (CMD)
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

## Compile the project

```bash
mvn clean install -DskipTests
```

This compiles all 22 modules and installs artifacts to the local Maven repository. Expected result: `BUILD SUCCESS` in approximately 2 minutes.

## Run tests

### Unit tests only (no Docker required)

```bash
mvn test
```

Runs 8 unit tests across 5 modules. Expected result: all tests pass.

### Integration tests (requires Docker)

```bash
mvn verify -Pfailsafe
```

Note: Integration tests (`*IT.java`) require Docker running for Testcontainers (PostgreSQL). If Docker is not available, these tests will fail.

## Run the application

### 1. Start PostgreSQL

**Option A: Docker**
```bash
docker run -d \
  --name hotel-postgres \
  -e POSTGRES_DB=hotel_saas \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:17
```

**Option B: Existing PostgreSQL**
Create a database named `hotel_saas` accessible with user `postgres` / password `postgres` on `localhost:5432`.

### 2. Create tenant schemas

Connect to the database and create the required schemas:

```sql
CREATE SCHEMA IF NOT EXISTS platform;
CREATE SCHEMA IF NOT EXISTS htl_royal_palm;
CREATE SCHEMA IF NOT EXISTS htl_sunset_mauritius;
```

Note: Without Flyway migrations, tables must be created manually or `ddl-auto` must be changed to `update` for initial setup.

### 3. Start the application

```bash
# From project root
java -jar hotel-boot-app/target/hotel-boot-app-0.0.1-SNAPSHOT.jar

# Or with Maven
mvn spring-boot:run -pl hotel-boot-app
```

The application starts on port **8080**.

### 4. Verify

```bash
curl http://localhost:8080/api/system/context -H "X-Tenant-Code: royal-palm"
```

## Docker stack (PostgreSQL + Observability)

The full stack includes PostgreSQL, the application, OpenTelemetry Collector, Prometheus, Grafana, Tempo, and Loki.

```bash
cd docker
docker compose -f docker-compose.full-stack.yml up -d
```

| Service | Port | URL |
|---------|------|-----|
| Application | 8080 | http://localhost:8080 |
| PostgreSQL | 5432 | jdbc:postgresql://localhost:5432/hotelplatform |
| Grafana | 3000 | http://localhost:3000 (admin/admin) |
| Prometheus | 9090 | http://localhost:9090 |
| Tempo | 3200 | http://localhost:3200 |
| Loki | 3100 | http://localhost:3100 |
| OTel Collector (gRPC) | 4317 | - |
| OTel Collector (HTTP) | 4318 | - |

Note: The docker-compose stack uses different database credentials (`hotel`/`hotel`/`hotelplatform`) than the default application.yml (`postgres`/`postgres`/`hotel_saas`). The docker-compose passes environment variables to override.

## Provision a local tenant

Tenants are statically configured in `hotel-boot-app/src/main/resources/application.yml`:

```yaml
hotelplatform:
  platform:
    directory:
      tenants:
        - tenant-code: royal-palm
          schema-name: htl_royal_palm
          primary-domain: royal-palm.localtest.me
          active: true
        - tenant-code: sunset-mauritius
          schema-name: htl_sunset_mauritius
          primary-domain: sunset-mauritius.localtest.me
          active: true
```

To add a new tenant:
1. Add an entry to the `tenants` list in `application.yml`
2. Create the corresponding PostgreSQL schema
3. Restart the application

Tenant resolution works via:
- **HTTP header**: `X-Tenant-Code: royal-palm`
- **JWT claim**: `tenant_code` in the JWT token
- **Domain**: `royal-palm.localtest.me` (when domain resolution is enabled)

## Environment variables reference

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/hotel_saas` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
| `HOTELPLATFORM_SECURITY_JWT_SECRET` | `change-me-in-production-with-a-very-long-random-secret` | JWT signing secret (MUST change in production) |
| `HOTELPLATFORM_SECURITY_JWT_EXPIRATION_SECONDS` | `3600` | JWT token validity in seconds |
| `HOTELPLATFORM_MULTITENANCY_DEFAULT_SCHEMA` | `platform` | Default schema when no tenant is resolved |
| `HOTELPLATFORM_NOTIFICATIONS_EMAIL_ENABLED` | `false` | Enable email notifications |
| `HOTELPLATFORM_NOTIFICATIONS_SMS_ENABLED` | `false` | Enable SMS notifications |
| `HOTELPLATFORM_NOTIFICATIONS_WHATSAPP_ENABLED` | `false` | Enable WhatsApp notifications |
| `MANAGEMENT_OTLP_METRICS_EXPORT_URL` | `http://localhost:4318/v1/metrics` | OpenTelemetry metrics endpoint |
| `MANAGEMENT_TRACING_SAMPLING_PROBABILITY` | `1.0` | Trace sampling probability (0.0-1.0) |
| `HOTEL_NOTIFICATION_OUTBOX_FIXED_DELAY_MS` | `15000` | Outbox polling interval (ms) |
| `HOTEL_NOTIFICATION_OUTBOX_CLAIM_BATCH_SIZE` | `25` | Strict outbox claim batch size |
| `HOTEL_NOTIFICATION_OUTBOX_STRICT_FIXED_DELAY_MS` | `8000` | Strict outbox polling interval (ms) |
