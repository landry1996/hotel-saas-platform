# Approval Notifications, ABAC Contextuel, Locking Strict et Tests Spring Boot

Ce lot ajoute quatre renforcements importants sur le squelette v14.

## 1. Notifications branchées sur les événements d'approbation

Dans `notification-management`, trois stratégies ont été ajoutées :
- `ApprovalRequestedNotificationStrategy`
- `ApprovalApprovedNotificationStrategy`
- `ApprovalRejectedNotificationStrategy`

Cela permet de générer automatiquement des notifications internes quand :
- une demande de validation est créée ;
- une demande est approuvée ;
- une demande est rejetée.

## 2. ABAC contextuel plus réaliste

Dans `identity-access`, la politique composite a été enrichie avec :
- `TenantScopeAccessPolicyStrategy`
- `DepartmentResourceAccessPolicyStrategy`
- `OwnershipContextAccessPolicyStrategy`

On couvre désormais plus proprement les contraintes de :
- tenant obligatoire ;
- département compatible avec la ressource ;
- ownership requis pour certaines actions sensibles (`APPROVE`, `EXECUTE`, `CLOSE`, `WRITE`).

## 3. Verrouillage métier plus strict

Dans `finance-management` :
- `ApprovalRequestJpaRepository` expose `findByIdForUpdate(...)` avec verrou pessimiste ;
- `AccountingPeriodCloseJobJpaRepository` expose `findByIdForUpdate(...)` ;
- les entités JPA critiques portent désormais un champ `@Version` pour renforcer l'optimistic locking ;
- `ApprovalWorkflowApplicationService` interdit désormais l'approbation ou le rejet hors statut `PENDING` ;
- `AccountingPeriodClosingService` n'exécute plus une clôture si le job n'est pas en statut `STARTED`.

## 4. Tests Spring Boot initiaux multi-tenant

Ajouts :
- `IdentityAccessMultiTenantSpringBootTest`
- `FinanceApprovalWorkflowSpringBootTest`

Ces tests posent un socle utile pour l'évolution vers des tests d'intégration multi-tenant plus complets.
