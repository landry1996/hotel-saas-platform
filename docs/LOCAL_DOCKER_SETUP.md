# Local Docker Setup

## Prerequisites

- Docker Desktop (or Docker Engine + Compose plugin)
- Java 21 (for running the app locally)
- Maven 3.9+ (for local builds)

---

## Option A — PostgreSQL only (app runs on host)

Best for active development: the app reloads fast, IDE debugging works, logs go to `logs/`.

```bash
# 1. Start PostgreSQL
docker compose -f docker/docker-compose.yml up -d

# 2. Run the app with the local Spring profile
JAVA_HOME="C:/Program Files/Java/jdk-21" \
mvn spring-boot:run -pl hotel-boot-app \
  -Dspring-boot.run.profiles=local
```

PostgreSQL is exposed on **localhost:5433** (not 5432, to avoid conflicts with any local install).

The `local` profile configures:
- Datasource → `localhost:5433`
- OTel endpoints → `localhost:4318`
- Log file output → `logs/` directory (picked up by Promtail in Option B)

---

## Option B — PostgreSQL + observability (app runs on host)

Adds Prometheus, Grafana, Tempo, Loki, and Promtail alongside the app running locally.
Promtail reads log files from the `logs/` directory written by the app.

```bash
# 1. Start observability stack (includes PostgreSQL)
docker compose -f docker/docker-compose.observability.yml up -d

# 2. Run the app with the local profile
JAVA_HOME="C:/Program Files/Java/jdk-21" \
mvn spring-boot:run -pl hotel-boot-app \
  -Dspring-boot.run.profiles=local
```

---

## Option C — Full stack (app + everything in Docker)

All services run as containers. Promtail discovers app logs via the Docker socket.

```bash
# 1. (Optional) Copy env template
cp docker/.env.example docker/.env

# 2. Build and start everything
docker compose -f docker/docker-compose.full-stack.yml up -d --build
```

The app uses the `docker` Spring profile, which points the datasource and OTel endpoints at
the container service names (`postgres`, `otel-collector`).

---

## Service URLs

| Service     | URL                        |
|-------------|----------------------------|
| App API     | http://localhost:8080      |
| Swagger UI  | http://localhost:8080/swagger-ui.html |
| Grafana     | http://localhost:3000 (admin / admin) |
| Prometheus  | http://localhost:9090      |
| Tempo       | http://localhost:3200      |
| Loki        | http://localhost:3100      |
| PostgreSQL  | localhost:5433             |

---

## Stopping

```bash
# Option A
docker compose -f docker/docker-compose.yml down

# Option B
docker compose -f docker/docker-compose.observability.yml down

# Option C (keep volumes)
docker compose -f docker/docker-compose.full-stack.yml down

# Option C (destroy volumes too)
docker compose -f docker/docker-compose.full-stack.yml down -v
```

---

## Environment variables

All variables have sensible defaults. Override them in `docker/.env` (copy from `docker/.env.example`).

| Variable                | Default      | Description                    |
|-------------------------|--------------|--------------------------------|
| `POSTGRES_DB`           | hotel_saas   | Database name                  |
| `POSTGRES_USER`         | hotel        | Database user                  |
| `POSTGRES_PASSWORD`     | hotel        | Database password              |
| `POSTGRES_PORT`         | 5433         | Host port mapped to PG 5432    |
| `APP_PORT`              | 8080         | Host port for the Spring app   |
| `SPRING_PROFILES_ACTIVE`| docker       | Active Spring profile          |
| `GRAFANA_ADMIN_USER`    | admin        | Grafana admin login            |
| `GRAFANA_ADMIN_PASSWORD`| admin        | Grafana admin password         |
| `GRAFANA_PORT`          | 3000         | Grafana host port              |
| `PROMETHEUS_PORT`       | 9090         | Prometheus host port           |
| `TEMPO_PORT`            | 3200         | Tempo host port                |
| `LOKI_PORT`             | 3100         | Loki host port                 |
