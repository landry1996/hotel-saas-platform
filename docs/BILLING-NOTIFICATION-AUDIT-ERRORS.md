# Billing, Notification, Audit and Global API Errors

Ce lot ajoute quatre blocs structurants :

1. `billing-management` réel avec paiements, factures, events et strategies de génération.
2. `notification-management` branché sur les domain events du booking et du billing.
3. `audit-management` branché sur les actions critiques via des stratégies d’audit.
4. `technical-foundation` enrichi avec un modèle d’erreur API uniforme et un `@RestControllerAdvice` global.

## Patterns utilisés

- **Hexagonal architecture** : ports entrants / ports sortants / adapters.
- **Strategy** : génération des références de paiement et des numéros de facture ; transformation d’un domain event en notification ; transformation d’un domain event en audit log.
- **Event-driven inside modular monolith** : les modules réagissent aux événements sans couplage fort aux contrôleurs.
- **Mapper** : séparation modèle domaine / modèle persistence / DTO API.

## Endpoints ajoutés

- `POST /api/billing/payments`
- `GET /api/billing/reservations/{reservationId}/payments`
- `GET /api/billing/invoices`
- `GET /api/billing/invoices/{invoiceId}`
- `GET /api/notifications`
- `GET /api/audit/logs`

## Erreurs API

Toutes les erreurs REST passent désormais par un format unifié :

- `timestamp`
- `status`
- `error`
- `code`
- `message`
- `path`
- `fieldErrors`

Cela simplifie beaucoup le frontend Angular/React et prépare une API publique propre.
