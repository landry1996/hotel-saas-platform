# Enterprise IAM, fine-grained permissions, sessions and four-eyes approvals

This increment adds four major capabilities:

1. Fine-grained per-tenant permissions by module and action.
2. Enterprise session management with active session listing and revocation.
3. RFC6238-ready TOTP support with QR provisioning helpers.
4. Four-eyes approval workflow for sensitive finance and platform actions.

## Main endpoints

### IAM permissions
- `POST /api/platform/iam/permissions`
- `DELETE /api/platform/iam/permissions`
- `GET /api/platform/iam/permissions?tenantId=...&userId=...`

### Enterprise sessions
- `GET /api/platform/iam/sessions?tenantId=...&userId=...`
- `POST /api/platform/iam/sessions/revoke`
- `POST /api/platform/iam/sessions/revoke-all`

### Finance approvals
- `POST /api/finance/approvals`
- `POST /api/finance/approvals/approve`
- `POST /api/finance/approvals/reject`
- `GET /api/finance/approvals?tenantId=...`

## Design patterns used
- Strategy: permission evaluation, approval requirement decisions.
- Hexagonal ports/adapters: persistence and application orchestration stay isolated.
- Four-eyes control: requester cannot approve their own sensitive action.
- Extensibility-first model: approval actions are typed and can grow over time.
