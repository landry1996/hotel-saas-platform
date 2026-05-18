# Business Overview

> A non-technical introduction to Hotel SaaS Platform — what it is, who it is for, and the value it delivers.

---

## What is Hotel SaaS Platform?

Hotel SaaS Platform is a **complete digital management system for 5-star hotels**, delivered as a cloud-based service.

Instead of buying and maintaining their own software, hotels subscribe to the platform and get immediate access to all the tools they need to run their operations: from the moment a guest books a room, to the moment they check out and receive their invoice.

---

## Who is it for?

### Hotel Groups
A hotel group that operates multiple properties (e.g., a chain of 5-star resorts) can onboard all its hotels onto a single platform. Each hotel keeps its data completely private, but the group benefits from one shared infrastructure, one support team, and one monthly bill.

### Independent Luxury Hotels
An independent 5-star hotel gets enterprise-grade software at a fraction of the cost of building it themselves, with no need for an internal IT team to maintain servers.

### Hotel Management Companies
Companies that manage hotels on behalf of owners can use the platform to standardize operations across all the properties they manage.

---

## The problem it solves

Running a 5-star hotel requires coordinating many departments simultaneously:

- Front desk (check-ins, check-outs, room assignments)
- Housekeeping (room readiness, maintenance)
- Restaurant and bar (orders, billing)
- Concierge (guest requests, reservations at external venues)
- Finance (daily revenue reconciliation, period closing)
- Loyalty programs (points, tier upgrades, rewards)

Without an integrated system, each department uses a different tool, data gets duplicated, and nothing talks to each other. The platform **unifies all of these into a single coherent system**.

---

## Key use cases

### 1. Guest journey from booking to checkout

```
Guest books online
    → Room confirmed, loyalty points reserved
    → Pre-arrival concierge contact automated
    → Check-in: invoice generated, key issued, points credited
    → During stay: restaurant charges added to room bill
    → Checkout: final invoice, payment processed, survey sent
```

Every step is tracked, every charge is recorded, and the guest receives timely notifications at each milestone.

### 2. Multi-hotel management

A group with three resorts — each with its own brand, pricing, and staff — can be managed from a single login. The platform director sees consolidated reports; each hotel manager sees only their hotel's data.

### 3. Dynamic pricing

Room rates adjust automatically based on occupancy, season, and market demand. The revenue team sets rules once; the platform applies them in real time across all booking channels (direct website, OTAs, walk-in).

### 4. Period-end financial closing

At the end of each accounting period, a guided workflow ensures:
- All invoices are validated
- Revenue is recognized correctly
- A trial balance is generated automatically
- The finance director approves and the books are locked

No manual spreadsheets. No risk of forgetting a step.

### 5. Automated notifications

Guests receive booking confirmations, check-in reminders, and post-stay surveys automatically — via email, SMS, or WhatsApp — without any manual action from staff.

---

## Business value

| Benefit | Detail |
|---------|--------|
| **Lower operational cost** | One platform replaces 5–10 siloed tools |
| **Faster onboarding** | A new hotel is live in hours, not months |
| **Data integrity** | Every transaction is recorded and auditable |
| **Guest satisfaction** | Timely, personalized communication at every touchpoint |
| **Revenue optimization** | Dynamic pricing and channel synchronization maximize occupancy revenue |
| **Compliance & auditability** | Full audit trail for every action — required for luxury brand standards |
| **Scalability** | Adding a new hotel costs near-zero infrastructure overhead |

---

## How the SaaS model works

The platform is **multi-tenant**: many hotels share the same software installation, but their data is completely separated at the database level. Think of it like an apartment building — shared structure, private units.

```
┌─────────────────────────────────────────┐
│         Hotel SaaS Platform             │
│                                         │
│  ┌────────────┐   ┌────────────────┐    │
│  │ Royal Palm │   │Sunset Mauritius│    │
│  │  (tenant)  │   │   (tenant)     │    │
│  │ own schema │   │  own schema    │    │
│  └────────────┘   └────────────────┘    │
│                                         │
│  Shared: app servers, monitoring, infra │
└─────────────────────────────────────────┘
```

Each hotel (tenant) gets:
- Its own isolated data
- Its own users and roles
- Its own configuration (pricing, notifications, branding)
- Its own Flyway-managed database schema

---

## Pricing model (illustration)

The platform is designed for a **subscription model**:

- Monthly fee per hotel property
- Optional add-ons: revenue intelligence, advanced analytics, distribution channels
- Usage-based SMS/WhatsApp notifications (pass-through Twilio/Meta costs)

The `feature_flags` and `subscription_plans` tables are already part of the platform schema, ready for billing integration.

---

## Summary

Hotel SaaS Platform gives hotel groups and independent luxury properties the technology backbone they need to deliver an exceptional guest experience — without the cost and complexity of building and maintaining enterprise software themselves.

It is designed to be **reliable, secure, and complete**: covering every operational need from the front desk to the finance department, from one guest to ten thousand, from one hotel to a hundred.
