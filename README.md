# Hotel SaaS Platform

Modular monolith Spring Boot skeleton for a multi-tenant hotel SaaS.

## Platform baseline

- Spring Boot: **4.0.5**
- Java: **21**
- Packaging: **Maven multi-module**
- Style: **Hexagonal architecture by module**
- Tenancy: **platform schema + hotel schema per tenant**

## Module order

1. shared-kernel
2. technical-foundation
3. platform-core
4. identity-access
5. tenant-provisioning
6. guest-management
7. inventory-management
8. booking-management
9. billing-management
10. pricing-management
11. loyalty-management
12. service-ops
13. restaurant-management
14. event-management
15. concierge-management
16. distribution-management
17. staff-management
18. notification-management
19. audit-management
20. hotel-boot-app

## Package convention

Base package: `com.toltect.hotelplatform`

Each business module follows:

```text
src/main/java/com/toltect/hotelplatform/<module>/
  domain/
    model/
    valueobject/
    event/
    service/
    exception/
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
    messaging/
    scheduler/
    config/
```

## Build

```bash
mvn clean verify
```


## Stack locale complète
- `docker/docker-compose.full-stack.yml` lance PostgreSQL, l'application et la stack d'observabilité complète.
