# Advanced billing, notification dispatch, audit enrichment and tests

This iteration adds four important blocks on top of the existing modular monolith skeleton.

## 1. Billing management advanced
- invoice issuing use case
- refund use case
- tax calculation strategy
- invoice settlement strategy
- refund persistence model and DTO
- richer payment/invoice statuses

## 2. Notification dispatch
- dispatch port introduced
- logging adapters for EMAIL, SMS, WHATSAPP and INTERNAL channels
- domain-event-driven dispatch continues to work
- notification state moves from PENDING to SENT / FAILED

## 3. Audit enriched with execution context
- tenant code from TenantContextHolder
- request id and client IP from RequestContextHolder
- actor identifier resolved from SecurityFacade
- refund events now audited too

## 4. Tests
- unit tests added for billing application service
- unit tests added for notification application service
- unit tests added for audit application service

## Next recommended step
- tenant-side repositories and integration tests with PostgreSQL/Testcontainers
- mail/SMS/WhatsApp provider adapters (real implementations)
- invoice lines, taxes per jurisdiction, accounting exports
- observability: metrics, tracing and dashboards per tenant
