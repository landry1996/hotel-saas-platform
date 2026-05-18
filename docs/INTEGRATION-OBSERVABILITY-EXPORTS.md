# Integration tests, accounting exports, real dispatch providers, observability

## Added in this iteration

### Billing
- `InvoiceLine` domain object
- persistence table/entity `facture_ligne`
- `AddInvoiceLineUseCase`
- `ExportAccountingUseCase`
- export strategies:
  - `CsvAccountingExportStrategy`
  - `JsonAccountingExportStrategy`
- endpoints:
  - `POST /api/billing/invoice-lines`
  - `GET /api/billing/invoices/{invoiceId}/lines`
  - `POST /api/billing/exports/accounting`

### Notification real provider adapters
- `SmtpEmailNotificationDispatchAdapter`
- `TwilioSmsNotificationDispatchAdapter`
- `MetaWhatsAppNotificationDispatchAdapter`
- `NotificationDispatchProperties`

These adapters are intentionally provider-ready, but still simple enough to be evolved safely later using:
- Strategy pattern
- Adapter pattern
- fallback dispatch chains
- retry/outbox patterns

### Observability by tenant
- `TenantMetricsService`
- `TenantHttpMetricsFilter`
- `ObservabilityProperties`
- domain event metrics listener

Metrics emitted:
- `hotelplatform.http.requests`
- `hotelplatform.http.request.duration`
- `hotelplatform.domain.events`

Recommended dashboards:
- requests per tenant
- P95 latency per tenant
- failed notifications per channel
- billing exports generated per tenant
- domain events per tenant

### Integration testing
- parent BOM for Testcontainers
- base PostgreSQL container support
- first persistence integration test for billing invoice lines

## Recommended next step after this lot
1. outbox + retry for notifications
2. accounting journal model with debit/credit entries
3. OpenTelemetry tracing with tenant tags
4. Grafana / Loki / Tempo / Prometheus docker-compose for local observability
5. contract tests for dispatch providers
