# IAM enterprise, RBAC/ABAC, clôture comptable et CI/CD

Ce lot ajoute quatre axes structurants :

## 1. IAM enterprise
- refresh token persistant côté `platform`
- rotation de refresh token par famille
- révocation explicite
- amorce MFA TOTP avec secret dédié
- endpoints `/api/platform/iam/*`

## 2. RBAC / ABAC
- `AccessPolicyStrategy`
- composition de stratégies : rôle, ownership, département
- base prête pour brancher des politiques plus fines par ressource et par action

## 3. Workflow de clôture comptable
- `AccountingPeriodCloseJob`
- orchestration en plusieurs étapes via `ClosingStepStrategy`
- endpoints `/api/finance/period-closing/*`
- extension naturelle vers lock comptable, écritures d'ajustement, exports de clôture

## 4. CI/CD
- GitHub Actions : build, tests, image Docker, scan Trivy
- GitLab CI : build, verify, scan filesystem

## Patterns utilisés
- Strategy pattern : rotation refresh token, politiques d'accès, étapes de clôture
- Adapter pattern : persistence adapters
- Hexagonal ports in / ports out
- Orchestration applicative

## Suite logique
- brancher un vrai provider TOTP RFC6238
- enrichir les permissions par tenant et par module métier
- ajouter approbation à 4 yeux sur clôture comptable
- durcir CI/CD avec SBOM, SAST, dependency review et signature d'image
