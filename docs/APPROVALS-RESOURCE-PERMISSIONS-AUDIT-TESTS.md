# Approvals, permissions par ressource, audit et tests

Ce lot ajoute quatre blocs principaux.

## 1. Intégration complète approval workflow + period closing execute

Le démarrage d'une clôture comptable crée maintenant :
- un `AccountingPeriodCloseJob`
- une `ApprovalRequest`
- un pont `AccountingPeriodCloseApprovalBridge`

L'exécution de la clôture (`execute`) vérifie explicitement que la demande liée est `APPROVED`.
Si le statut est `PENDING` ou `REJECTED`, l'exécution est refusée.

## 2. Permissions par ressource métier

Dans `identity-access` :
- `ResourcePermissionGrant`
- `LoadResourcePermissionGrantPort`
- `SaveResourcePermissionGrantPort`
- `ResourcePermissionGrantJpaAdapter`
- `ResourcePermissionAdministrationService`
- `ResourcePermissionAuthorizationService`

Cas d'usage visés :
- approbation sur une période comptable spécifique
- accès à une réservation donnée
- droit d'édition sur une chambre donnée
- droits contextuels par ressource

## 3. Audit enrichi des décisions d'approbation

Nouveaux événements métier :
- `ApprovalRequestedEvent`
- `ApprovalApprovedEvent`
- `ApprovalRejectedEvent`

Listener ajouté dans `audit-management` :
- `ApprovalDecisionAuditListener`

## 4. Tests

Ajouts :
- test unitaire `AccountingPeriodClosingServiceTest`
- test unitaire `ResourcePermissionAuthorizationServiceTest`
- test d'intégration `ResourcePermissionGrantJpaAdapterIT`
- test d'intégration `AccountingPeriodCloseApprovalBridgeJpaAdapterIT`

## 5. Évolution suivante recommandée

Bloc utile après ce lot :
- brancher les `Approval...Event` sur `notification-management`
- enrichir l'ABAC avec contexte métier réel
- ajouter un vrai workflow multi-step pour les actions sensibles
- ajouter des tests Testcontainers Spring Boot complets sur `identity-access` et `finance-management`
