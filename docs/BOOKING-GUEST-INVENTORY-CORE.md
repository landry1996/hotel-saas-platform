# Booking / Guest / Inventory core generated

Ce lot ajoute un noyau métier initial, dans la structure existante du projet :

- guest-management
  - création client
  - lecture client
  - adapter JPA `client`
- inventory-management
  - création type chambre
  - création chambre
  - lecture chambre
  - vérification de disponibilité de base
- booking-management
  - création réservation
  - lecture réservation
  - check-in
  - événements de domaine internes

## Patterns utilisés

- Hexagonal architecture par module
- Ports entrants / ports sortants
- Application service comme orchestrateur de cas d'usage
- Adapter pattern pour la persistance
- Domain event publisher pour préparer les évolutions futures

## Endpoints ajoutés

- `POST /api/guests`
- `GET /api/guests`
- `GET /api/guests/{guestId}`
- `POST /api/inventory/room-types`
- `POST /api/inventory/rooms`
- `GET /api/inventory/rooms`
- `GET /api/inventory/rooms/{roomId}`
- `POST /api/bookings`
- `GET /api/bookings`
- `GET /api/bookings/{reservationId}`
- `POST /api/bookings/{reservationId}/check-in`

## Remarques

- La disponibilité chambre est contrôlée via une requête de conflit sur `reservation`.
- Ce lot prépare les futurs patterns Strategy, Specification et Domain Policies sans casser la structure actuelle.
- Les anciens fichiers `Module*` ont été conservés pour ne pas casser le squelette précédent.
