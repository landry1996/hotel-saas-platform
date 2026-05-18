# WORKFLOW E2E / ABAC / APPROVALS

Ce lot ajoute quatre éléments structurants :

1. **Tests Testcontainers multi-tenant bout en bout**
   - `IdentityAccessMultiTenantEndToEndIT`
   - `FinanceClosingWorkflowMultiTenantIT`

2. **ABAC plus fin par ressource réelle**
   - `RealResourceOwnershipAccessPolicyStrategy`
   - `RealDepartmentScopedAccessPolicyStrategy`

3. **Notification outbox pour approvals et clôture comptable**
   - les événements `ApprovalRequestedEvent`, `ApprovalApprovedEvent`, `ApprovalRejectedEvent`, `PeriodClosingStartedEvent`, `PeriodClosingExecutedEvent`
     sont pris en charge par le listener de notifications, ce qui alimente automatiquement l'outbox existante.

4. **Workflow complet clôture comptable + approbation + notification + audit**
   - `AccountingPeriodClosingService.start(...)` crée le job + la demande d'approbation + le bridge + publie `PeriodClosingStartedEvent`
   - `ApprovalWorkflowApplicationService.approve(...)` publie `ApprovalApprovedEvent`
   - `AccountingPeriodClosingService.execute(...)` vérifie que l'approbation est `APPROVED`, exécute les étapes de clôture, puis publie `PeriodClosingExecutedEvent`
   - `notification-management` transforme ces événements en notifications et les pousse dans l'outbox
   - `audit-management` journalise les événements sensibles de clôture

## Décision d'architecture

Le workflow reste **synchrone pour l'orchestration métier critique**
mais **asynchrone pour le dispatch des notifications** grâce à l'outbox.

C'est le bon compromis pour :
- garantir la cohérence métier
- limiter les couplages runtime
- préparer une future externalisation par bus d'événements

## Format recommandé des ressources ABAC

Exemples :
- `RESERVATION:{tenantId}:{ownerUserId}:{reservationId}`
- `ACCOUNTING_PERIOD:{tenantId}:{departmentCode}:{periodId}`
- `FINANCE_EXPORT:{tenantId}:{departmentCode}:{exportId}`

Ce format permet de garder `PermissionContext` simple tout en enrichissant la décision ABAC sans explosion des DTO.
