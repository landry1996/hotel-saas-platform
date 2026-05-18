# Developer Guide

---

## Getting started

### Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 21 | Set `JAVA_HOME` to this installation |
| Maven | 3.9+ | Use the project wrapper if available |
| Docker / Podman | Any recent | For running PostgreSQL and tests |
| IDE | IntelliJ IDEA (recommended) | Enable annotation processing for MapStruct/Lombok |

### IDE setup (IntelliJ IDEA)

1. **Import** the project as a Maven project (File → Open → select `pom.xml`)
2. **Enable annotation processing**: Settings → Build → Compiler → Annotation Processors → Enable
3. **Lombok plugin**: Install the Lombok IntelliJ plugin if not already installed
4. **Java 21 SDK**: Project Structure → Project → SDK → select JDK 21

### First build

```bash
export JAVA_HOME=/path/to/jdk-21
mvn clean package -DskipTests
```

Expected: `BUILD SUCCESS` with the assembled JAR in `hotel-boot-app/target/`.

---

## Code conventions

### Naming

| Element | Convention | Example |
|---------|-----------|---------|
| Aggregate root | Noun, singular | `Guest`, `Reservation`, `Invoice` |
| Use case interface (port/in) | `<Verb><Noun>UseCase` | `RegisterGuestUseCase` |
| Repository port (port/out) | `<Save|Load|Find><Noun>Port` | `SaveGuestPort`, `LoadGuestPort` |
| Application service | `<Module>ApplicationService` | `GuestApplicationService` |
| Command | `<Verb><Noun>Command` (record) | `RegisterGuestCommand` |
| Query | `<Find|Search><Noun>Query` (record) | `FindAvailableRoomsQuery` |
| Domain event | `<Noun><PastVerb>Event` | `GuestRegisteredEvent`, `ReservationCreatedEvent` |
| JPA entity | `<Noun>JpaEntity` | `ClientJpaEntity`, `ReservationJpaEntity` |
| REST controller | `<Noun>Controller` | `GuestController`, `BookingController` |
| DTO | `<Noun>Dto` or `<Noun>Request` | `GuestDto`, `CreateReservationRequest` |
| Mapper | `<Noun>Mapper` | `GuestMapper`, `GuestPersistenceMapper` |

### Package structure

Every new module **must** follow this exact package layout:

```
com.toltect.hotelplatform.<module>/
    domain/
        model/
        valueobject/
        event/
        service/
        port/in/
        port/out/
    application/
        command/
        query/
        dto/
        mapper/
        service/
    infrastructure/
        web/
        persistence/
            entity/
            repository/
        config/
        scheduler/    (only if needed)
```

### Java style

- **No comments** unless the WHY is non-obvious (not the WHAT)
- **Records** for commands, queries, DTOs, value objects (immutable by design)
- **No public fields** in domain models — expose state via methods
- **Fail fast** in domain constructors — validate invariants immediately
- **Wildcard imports** are acceptable within the same module

### Forbidden patterns

- `@Autowired` on fields — use constructor injection only
- `@Transactional` on controllers or domain services — application services only
- Direct JPA repository calls from controllers — always go through the use case
- Cross-module JPA entity imports — only share domain types via `shared-kernel`
- `TenantContextHolder.set()` in business code — only `TenantResolutionFilter` sets it

---

## Creating a new module

Follow these steps to add a new domain module (example: `wellness-management`).

### Step 1 — Create the Maven module

Create the directory and `pom.xml`:

```xml
<!-- wellness-management/pom.xml -->
<project xmlns="http://maven.apache.org/POM/4.0.0" ...>
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.toltect</groupId>
        <artifactId>hotel-saas-platform</artifactId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>

    <artifactId>wellness-management</artifactId>
    <name>wellness-management</name>
    <packaging>jar</packaging>

    <dependencies>
        <dependency><groupId>com.toltect</groupId><artifactId>shared-kernel</artifactId><version>${project.version}</version></dependency>
        <dependency><groupId>com.toltect</groupId><artifactId>technical-foundation</artifactId><version>${project.version}</version></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
        <dependency><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><optional>true</optional></dependency>
        <dependency><groupId>org.mapstruct</groupId><artifactId>mapstruct</artifactId></dependency>
        <!-- test -->
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
        <dependency><groupId>org.testcontainers</groupId><artifactId>junit-jupiter</artifactId><scope>test</scope></dependency>
        <dependency><groupId>org.testcontainers</groupId><artifactId>postgresql</artifactId><scope>test</scope></dependency>
        <dependency><groupId>com.toltect</groupId><artifactId>technical-foundation</artifactId><version>${project.version}</version><type>test-jar</type><scope>test</scope></dependency>
    </dependencies>
</project>
```

### Step 2 — Register in the root pom

Add the module to `pom.xml` (root) before `hotel-boot-app`:

```xml
<modules>
    ...
    <module>wellness-management</module>   <!-- add here -->
    <module>hotel-boot-app</module>
</modules>
```

### Step 3 — Add to hotel-boot-app dependencies

```xml
<!-- hotel-boot-app/pom.xml -->
<dependency>
    <groupId>com.toltect</groupId>
    <artifactId>wellness-management</artifactId>
    <version>${project.version}</version>
</dependency>
```

### Step 4 — Create the package structure

```
wellness-management/src/main/java/com/toltect/hotelplatform/wellness/
    domain/
        model/WellnessService.java          # Aggregate root
        valueobject/WellnessServiceId.java
        event/WellnessServiceBookedEvent.java
        port/in/BookWellnessServiceUseCase.java
        port/out/SaveWellnessServicePort.java
        port/out/LoadWellnessServicePort.java
    application/
        command/BookWellnessServiceCommand.java
        dto/WellnessServiceDto.java
        mapper/WellnessServiceMapper.java
        service/WellnessApplicationService.java
    infrastructure/
        web/WellnessController.java
        persistence/
            entity/WellnessServiceJpaEntity.java
            repository/WellnessServiceJpaRepository.java
        config/WellnessModuleConfiguration.java
```

### Step 5 — Create the domain model

```java
// domain/model/WellnessService.java
public class WellnessService {
    private final WellnessServiceId id;
    private String name;
    private Money price;
    private WellnessServiceStatus status;

    public static WellnessService create(String name, Money price) {
        Objects.requireNonNull(name, "name required");
        Objects.requireNonNull(price, "price required");
        return new WellnessService(WellnessServiceId.generate(), name, price, WellnessServiceStatus.AVAILABLE);
    }
}
```

### Step 6 — Implement the application service

```java
@Service
@Transactional
public class WellnessApplicationService implements BookWellnessServiceUseCase {

    private final SaveWellnessServicePort savePort;
    private final WellnessServiceMapper mapper;
    private final ApplicationEventPublisher events;

    @Override
    public WellnessServiceDto book(BookWellnessServiceCommand command) {
        WellnessService service = WellnessService.create(command.name(), command.price());
        WellnessService saved = savePort.save(service);
        events.publishEvent(new WellnessServiceBookedEvent(saved.getId()));
        return mapper.toDto(saved);
    }
}
```

### Step 7 — Add a Flyway migration (if new tables needed)

If the domain requires new tables in tenant schemas, add a migration:

```sql
-- tenant-provisioning/src/main/resources/db/platform/V9__wellness_tables.sql
-- This will run on ALL tenant schemas when applied via TenantSchemaMigrationService
CREATE TABLE wellness_services (
    id          UUID PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    price_amount NUMERIC(19,4) NOT NULL,
    price_currency VARCHAR(3) NOT NULL,
    status      VARCHAR(50) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### Step 8 — Write tests

```java
@SpringBootTest
@Transactional
class WellnessApplicationServiceTest extends AbstractPostgresContainerTest {

    @Autowired
    private BookWellnessServiceUseCase bookWellness;

    @Test
    void shouldBookWellnessService() {
        var result = bookWellness.book(new BookWellnessServiceCommand("Spa", Money.of(150, "EUR")));
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Spa");
    }
}
```

---

## Module dependency rules

When deciding if module A can depend on module B, ask:

1. Does B sit below A in the dependency graph? If yes → allowed.
2. Would adding this dependency create a cycle? If yes → forbidden.
3. Can you communicate via a shared-kernel type or a domain event instead? If yes → prefer that.

Cross-module communication options (in order of preference):

| Option | When to use |
|--------|------------|
| Domain event | Async, decoupled, different bounded context |
| Shared use case interface | A needs to call B synchronously, B is a dependency |
| Shared DTO from shared-kernel | Both modules need the same value object |

---

## Working with the multi-tenancy system

### Setting tenant context in tests

```java
@BeforeEach
void setTenantContext() {
    TenantContextHolder.set(new TenantContext("royal-palm", "htl_royal_palm"));
}

@AfterEach
void clearTenantContext() {
    TenantContextHolder.clear();
}
```

### Testing tenant isolation

Always write at least one test that verifies data created for tenant A is not visible from tenant B:

```java
@Test
void shouldIsolateDataBetweenTenants() {
    TenantContextHolder.set(new TenantContext("royal-palm", "htl_royal_palm"));
    var guestA = registerGuest.register(new RegisterGuestCommand("Alice", "M", "alice@a.com"));

    TenantContextHolder.set(new TenantContext("sunset-mauritius", "htl_sunset_mauritius"));
    assertThat(guestLookup.findById(guestA.id())).isEmpty();
}
```

---

## Useful Maven commands

```bash
# Build without tests
mvn clean package -DskipTests

# Build a single module and its dependencies
mvn clean install -pl guest-management -am

# Run tests in a specific module
mvn test -pl guest-management

# Generate MapStruct sources (runs during compile)
mvn generate-sources -pl guest-management

# Check dependency tree
mvn dependency:tree -pl hotel-boot-app

# Check for dependency updates
mvn versions:display-dependency-updates
```

---

## Git workflow

1. Create a feature branch from `main`: `git checkout -b feature/wellness-module`
2. Implement with tests
3. Run `mvn clean verify` — all tests must pass
4. Open a pull request against `main`
5. A peer reviews the hexagonal structure, naming, and test coverage
6. Squash and merge

Branch naming: `feature/<description>`, `fix/<description>`, `refactor/<description>`

Commit message format:
```
feat(wellness): add spa booking use case

fix(billing): handle zero-amount invoice edge case

refactor(guest): extract email validation to value object
```
