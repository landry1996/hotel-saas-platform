# Testing Guide

---

## Testing philosophy

This project favors **integration tests over unit tests** for the persistence and application layers. The rationale:

> Mocking the database catches almost nothing. The bugs that matter — schema mismatches, Hibernate mapping errors, multi-tenant query leakage, transaction boundary issues — only appear with a real database.

Tests use **Testcontainers** to spin up a real PostgreSQL 17 container per test suite. This means:
- No mocking of repositories or JPA
- No H2 in-memory database (which behaves differently from PostgreSQL)
- Test SQL is real SQL, including PostgreSQL-specific features

The domain layer (pure Java, no framework) can and should be unit-tested without Spring context.

---

## Test infrastructure

### AbstractPostgresContainerTest

All integration tests that need a database extend this base class:

```java
// technical-foundation/src/test/java/.../AbstractPostgresContainerTest.java
@Testcontainers
public abstract class AbstractPostgresContainerTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRESQL =
        new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("hotel_saas_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void registerDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      POSTGRESQL::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL::getPassword);
        registry.add("spring.flyway.enabled",      () -> false);
    }
}
```

Key points:
- The container is started **once per test class** (static field) — not per test method
- Flyway is **disabled** in tests — schema is managed by `@Sql` annotations or Hibernate `create-drop`
- `@DynamicPropertySource` overrides datasource properties before the Spring context starts

### Test jar dependency

The `AbstractPostgresContainerTest` class is published as a `test-jar` from `technical-foundation`, so any module can use it:

```xml
<!-- In any module's pom.xml -->
<dependency>
    <groupId>com.toltect</groupId>
    <artifactId>technical-foundation</artifactId>
    <version>${project.version}</version>
    <type>test-jar</type>
    <scope>test</scope>
</dependency>
```

---

## Running tests

### Run all tests

```bash
mvn clean verify
```

Requires Docker or Podman to be running (Testcontainers will pull PostgreSQL if not cached).

### Run a single module's tests

```bash
mvn test -pl guest-management
mvn test -pl billing-management
mvn test -pl identity-access
```

### Run a specific test class

```bash
mvn test -pl guest-management -Dtest=GuestApplicationServiceTest
mvn test -pl billing-management -Dtest=BillingApplicationServiceTest
```

### Run integration tests only

```bash
mvn verify -pl identity-access -Dspring.test.context.cache.maxSize=1
```

`spring.test.context.cache.maxSize=1` limits Spring context caching to avoid memory issues when running full-boot integration tests.

### Skip tests

```bash
mvn clean package -DskipTests
```

---

## Test types

### 1. Application service tests (integration)

These tests start a minimal Spring context, use a real PostgreSQL container, and test the full application service layer including persistence.

```java
@SpringBootTest
@Transactional
class GuestApplicationServiceTest extends AbstractPostgresContainerTest {

    @Autowired
    private RegisterGuestUseCase registerGuest;

    @Autowired
    private GuestLookupUseCase guestLookup;

    @Test
    void shouldRegisterGuestAndPersist() {
        // Given
        var command = new RegisterGuestCommand("Alice", "Martin", "alice@example.com");

        // When
        GuestDto result = registerGuest.register(command);

        // Then
        assertThat(result.id()).isNotNull();
        assertThat(guestLookup.findById(result.id()).email()).isEqualTo("alice@example.com");
    }

    @Test
    void shouldRejectDuplicateEmail() {
        registerGuest.register(new RegisterGuestCommand("Alice", "Martin", "alice@example.com"));

        assertThatThrownBy(() ->
            registerGuest.register(new RegisterGuestCommand("Bob", "Smith", "alice@example.com"))
        ).isInstanceOf(GuestAlreadyExistsException.class);
    }
}
```

**Available test classes:**

| Class | Module | What it tests |
|-------|--------|--------------|
| `GuestApplicationServiceTest` | guest-management | Guest registration, lookup, update |
| `BookingApplicationServiceTest` | booking-management | Reservations, availability, check-in/out |
| `BillingApplicationServiceTest` | billing-management | Invoice creation, payments |
| `NotificationApplicationServiceTest` | notification-management | Outbox entries, dispatch |
| `AuditApplicationServiceTest` | audit-management | Audit trail recording |
| `AccountingPeriodClosingServiceTest` | finance-management | Period close workflow |
| `ResourcePermissionAuthorizationServiceTest` | identity-access | Permission evaluation |

### 2. Full-boot integration tests

These start the complete Spring Boot context to test cross-module interactions:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IdentityAccessMultiTenantSpringBootTest extends AbstractPostgresContainerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldIssueJwtForValidCredentials() {
        // Full HTTP roundtrip: controller → service → DB → JWT response
    }

    @Test
    void shouldRejectCrossTenantAccess() {
        // Verify tenant isolation enforced at security layer
    }
}
```

### 3. Domain unit tests

The domain layer has no Spring dependencies and can be tested with plain JUnit:

```java
class ReservationTest {

    @Test
    void shouldNotAllowCheckInBeforeBookingDate() {
        Reservation reservation = Reservation.create(
            GuestId.generate(),
            RoomId.generate(),
            LocalDate.now().plusDays(5),   // check-in in 5 days
            LocalDate.now().plusDays(7)
        );

        assertThatThrownBy(() -> reservation.checkIn(LocalDate.now()))
            .isInstanceOf(EarlyCheckInException.class);
    }
}
```

No Spring context, no database, no Testcontainers — instant feedback.

---

## Test configuration

Tests use `src/test/resources/application-test.yml` (when present) to override properties. The most important override is always provided by `AbstractPostgresContainerTest` via `@DynamicPropertySource`.

For tests that need tenant context, set it explicitly:

```java
@BeforeEach
void setUp() {
    TenantContextHolder.set(new TenantContext("royal-palm", "htl_royal_palm"));
}

@AfterEach
void tearDown() {
    TenantContextHolder.clear();
}
```

---

## Writing new tests

### For a new application service

1. Extend `AbstractPostgresContainerTest`
2. Annotate with `@SpringBootTest` + `@Transactional`
3. Inject the use case interface (not the implementation)
4. Test happy path + business rule violations + edge cases

### For a new domain model

1. No base class needed
2. Plain JUnit 5 + AssertJ
3. Test state transitions, invariants, and domain rules

### Checklist for a complete test suite

- [ ] Happy path (creates/updates/deletes successfully)
- [ ] Validation errors (missing required fields)
- [ ] Business rule violations (duplicate, wrong state)
- [ ] Tenant isolation (operation on wrong tenant → rejected)
- [ ] Event publication (domain event is published on state change)

---

## CI/CD considerations

Testcontainers requires Docker to be available in the CI environment. Most CI platforms support this:

```yaml
# GitHub Actions example
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
      - run: mvn clean verify
        env:
          JAVA_HOME: ${{ env.JAVA_HOME }}
```

The PostgreSQL container is pulled once and cached between runs. First run takes ~30 seconds for the pull; subsequent runs reuse the cached image.
