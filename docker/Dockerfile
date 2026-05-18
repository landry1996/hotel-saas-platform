# ── Stage 1: Build ─────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

# Copy poms first for dependency layer caching
COPY pom.xml .
COPY shared-kernel/pom.xml shared-kernel/pom.xml
COPY technical-foundation/pom.xml technical-foundation/pom.xml
COPY platform-core/pom.xml platform-core/pom.xml
COPY identity-access/pom.xml identity-access/pom.xml
COPY tenant-provisioning/pom.xml tenant-provisioning/pom.xml
COPY guest-management/pom.xml guest-management/pom.xml
COPY inventory-management/pom.xml inventory-management/pom.xml
COPY booking-management/pom.xml booking-management/pom.xml
COPY billing-management/pom.xml billing-management/pom.xml
COPY pricing-management/pom.xml pricing-management/pom.xml
COPY loyalty-management/pom.xml loyalty-management/pom.xml
COPY service-ops/pom.xml service-ops/pom.xml
COPY restaurant-management/pom.xml restaurant-management/pom.xml
COPY event-management/pom.xml event-management/pom.xml
COPY concierge-management/pom.xml concierge-management/pom.xml
COPY distribution-management/pom.xml distribution-management/pom.xml
COPY staff-management/pom.xml staff-management/pom.xml
COPY finance-management/pom.xml finance-management/pom.xml
COPY audit-management/pom.xml audit-management/pom.xml
COPY notification-management/pom.xml notification-management/pom.xml
COPY revenue-intelligence-management/pom.xml revenue-intelligence-management/pom.xml
COPY housekeeping-management/pom.xml housekeeping-management/pom.xml
COPY guest-journey-management/pom.xml guest-journey-management/pom.xml
COPY workflow-management/pom.xml workflow-management/pom.xml
COPY guest-intelligence/pom.xml guest-intelligence/pom.xml
COPY property-management/pom.xml property-management/pom.xml
COPY hotel-boot-app/pom.xml hotel-boot-app/pom.xml

RUN mvn dependency:go-offline -q --no-transfer-progress

# Copy sources and build
COPY . .
RUN mvn clean package -DskipTests -q --no-transfer-progress

# ── Stage 2: Runtime ───────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /workspace/hotel-boot-app/target/hotel-boot-app-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
