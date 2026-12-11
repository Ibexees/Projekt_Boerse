
# Finance Bank — Architecture Documentation

## Overview

This directory contains the current target architecture
of the Finance Bank application.

The documentation separates technical diagrams from
their explanations and design decisions.

All diagrams are written in Mermaid.

## Architecture Diagrams

| No. | Diagram | Explanation |
|---:|---|---|
| 01 | [ER Diagram](01-er-diagram.md) | [Explanation](explanations/01-er-diagram.md) |
| 02 | [JPA Class Diagram](02-jpa-class-diagram.md) | [Explanation](explanations/02-jpa-class-diagram.md) |
| 03 | [DTO Class Diagram](03-dto-class-diagram.md) | [Explanation](explanations/03-dto-class-diagram.md) |
| 04 | [Services and Repositories](04-services-repositories.md) | [Explanation](explanations/04-services-repositories.md) |
| 05 | [Roles and Authentication](05-roles-authentication.md) | [Explanation](explanations/05-roles-authentication.md) |
| 06 | [Sequence Diagrams](06-sequence-diagrams.md) | [Explanation](explanations/06-sequence-diagrams.md) |
| 07 | [Three-Tier Architecture](07-three-tier-architecture.md) | [Explanation](explanations/07-three-tier-architecture.md) |

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Desktop Client | Java Swing |
| Application Server | WildFly 28.0.1 |
| Build Management | Maven |
| Deployment | EAR |
| Business Logic | Jakarta EJB |
| Persistence | Jakarta Persistence (JPA) |
| Database | H2 |
| Transaction Management | JTA |
| Client Communication | SOAP / XML / WSDL |
| External Communication | REST / JSON / HTTPS |
| Authentication | WildFly Elytron |
| Transport Security | HTTPS |
| Authentication Mechanism | HTTP Basic Authentication |
| Password Hashing | BCrypt |
| Authorization | Role-Based Access Control |

## Documentation Structure

```text
docs/diagrams/
├── README.md
├── OPEN_ISSUES.md
├── 01-er-diagram.md
├── 02-jpa-class-diagram.md
├── 03-dto-class-diagram.md
├── 04-services-repositories.md
├── 05-roles-authentication.md
├── 06-sequence-diagrams.md
├── 07-three-tier-architecture.md
└── explanations/
    ├── 01-er-diagram.md
    ├── 02-jpa-class-diagram.md
    ├── 03-dto-class-diagram.md
    ├── 04-services-repositories.md
    ├── 05-roles-authentication.md
    ├── 06-sequence-diagrams.md
    └── 07-three-tier-architecture.md
```

## Documentation Rules

- All documentation is written in English.
- Diagram files contain Mermaid diagrams and references
  to their explanations.
- Explanation files describe purpose, components,
  design decisions, and constraints.
- Unresolved technical questions are maintained
  in OPEN_ISSUES.md.
- Deprecated diagrams are not included.
- Architecture changes must be reflected in the
  corresponding diagrams and explanations.
- Documentation must remain consistent with the
  approved target architecture.

## Open Issues

See [OPEN_ISSUES.md](OPEN_ISSUES.md) for unresolved
technical questions and implementation verification tasks.


## Architecture Changes

### Corrected

- Unified entity attributes, primary keys, and relationships.
- Replaced double with BigDecimal for prices and calculated monetary amounts; market capitalization remains long.
- Corrected JPA mappings and composite primary keys.
- Unified DTO structures and method signatures.
- Removed business logic from JPA entities.
- Corrected service responsibilities and access permissions.
- Reduced 13 sequence diagrams to 6 without losing operations.

### Added

- TradeTransaction entity and transaction states.
- Optimistic Locking using @Version.
- Request-based idempotency using requestId.
- TradingCoordinator for sequential trading operations.
- TradingTransactionService for independent local transactions.
- Automatic Depot creation within customer creation.
- Elytron authentication with BCrypt and HTTPS.
- Role-based access control for EMPLOYEE and CUSTOMER.
- Deployment Diagram for a single WildFly instance.
- Separate explanations and centralized OPEN_ISSUES.md.

### Simplified

- Avoided separate Address, PersonRole, and Employee repositories, generic repositories, and new DTO mappers. The seven repositories and existing TradingResponseMapper remain.
- Avoided automatic compensation, reservation mechanisms,
  and EJB Timers.
- Preserved the existing Three-Tier Architecture
  and communication technologies.



## Post-Audit Refinements (2026-12-11)

- Preserved the existing six-field StockDTO and integral market capitalization.
- Standardized share quantity as int (Integer if needed in JPA).
- Set prices to DECIMAL(19,8) and amounts to DECIMAL(19,2).
- Routed depot quotes through StockService; reused REQUIRED and NOT_SUPPORTED without additional EJBs.
- Added internal manual completion for EXECUTED trades and explicit global blocking of unresolved trades.
- Defined average-cost partial sales and deletion after a full sale.

## Status

- Architecture documentation: Updated target design; technical details remain open
- Team approval: Pending
- Implementation verification: Pending

Last architecture revision: 2026-12-11

The documentation describes the target architecture,
not the verified current implementation.
