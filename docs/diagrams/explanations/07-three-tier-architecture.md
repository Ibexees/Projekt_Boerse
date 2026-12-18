
# Three-Tier Architecture — Explanation

## Purpose

The Finance Bank application follows a Three-Tier
Architecture that separates presentation, business logic,
and data persistence.

The external Trading Service provides stock market
information and executes trading operations.

## Components

### Client Tier

| Component | Responsibility |
|---|---|
| Java Swing GUI | User interface and data input. |
| SOAP Client | Communication with the WildFly Server. |
| DTOs | Transfer and display of application data. |

The Client Tier does not directly access the database
or the external Trading Service.

### Logic Tier

The Logic Tier runs on WildFly 28 using Java 17.

| Component | Responsibility |
|---|---|
| WildFly Elytron | Authentication and Security Context. |
| CustomerService | Customer management. |
| BankService | Bank volume information. |
| DepotService | Portfolio management and value calculations. |
| StockService | Stock information and trading operations. |
| CurrentUserService | Authenticated user identification. |
| TradingCoordinator | Sequential execution of trading operations. |
| TradingTransactionService | Independent local trading transactions. |
| Repositories | Database access through JPA. |
| StockExchangeManager | REST communication with the external Trading Service. |

### Data Tier

The Data Tier uses an H2 Database to store:

- Personal information and password hashes.
- Customer and employee records.
- Security roles.
- Bank information.
- Customer depots.
- Stock positions.
- Stock information.
- Trading transactions.

JPA Entities represent the persistent data model.

Database access is managed through Repositories
and EntityManager.

### External System

The external Trading Service provides:

- Stock Search
- Stock Quote
- Stock History
- Buy
- Sell

The external system is not part of the three internal
application tiers.

StockExchangeManager manages communication
with this external system.

### Communication

| Connection | Technology |
|---|---|
| Client to WildFly | SOAP / XML / HTTPS |
| Client Authentication | HTTP Basic Authentication |
| SOAP Contract | WSDL |
| Internal Service Communication | EJB / Dependency Injection |
| Repository to Database | JPA / JDBC |
| Elytron to Database | JDBC Realm |
| WildFly to Trading Service | REST / JSON / HTTPS |

TradingResponseMapper handles external responses.

Internal dependencies do not represent additional
public SOAP endpoints.

### Deployment

| Component | Deployment |
|---|---|
| Swing Client | User computer. |
| WildFly 28 | Single application server instance. |
| Java 17 | Application runtime. |
| EAR | Existing application deployment package. |
| H2 Database | WildFly environment. |
| Trading Service | External server. |

The three logical tiers do not require three
separate physical servers.

## Design Decisions

| Decision | Reason |
|---|---|
| Three-Tier Architecture | Separates presentation, business logic, and persistence. |
| Java Swing | Preserves the existing desktop application architecture. |
| SOAP and WSDL | Preserves the existing client-server communication contract. |
| HTTPS and HTTP Basic Authentication | Provides protected communication without JWT. |
| WildFly Elytron | Reuses the built-in security framework. |
| EJB Services | Supports business logic and container-managed transactions. |
| Separate Repositories | Separates database access from business logic. |
| JPA and JDBC | Provides standardized persistence and database access. |
| H2 Database | Avoids additional database infrastructure. |
| Existing StockExchangeManager | Reuses the external REST implementation. |
| Single WildFly instance | Reduces deployment complexity. |
| Singleton TradingCoordinator | Serializes trading operations within one server instance. |
| Separate TradingTransactionService | Supports independent local transactions. |

### Transaction Boundaries

Repositories use MANDATORY and require an
active transaction.

Services define local transaction boundaries.

TradingTransactionService executes three independent
transactions using REQUIRES_NEW.

TradingCoordinator uses NOT_SUPPORTED and
a Singleton WRITE Lock.

External REST requests are executed by StockExchangeManager with NOT_SUPPORTED. DepotService and StockService quote/cache use REQUIRED; the transaction is suspended during REST and resumes afterward. DepotService calls StockService rather than StockExchangeManager directly. No additional EJB is required for these reads/cache updates.

## Constraints

- Only one WildFly instance is supported.
- No WildFly cluster.
- No Load Balancer.
- No Docker.
- No Kubernetes.
- No separate database server.
- No message broker.
- No microservices.
- No direct database access from the Swing Client.
- Internal services and repositories are not exposed
  as SOAP endpoints.
- External REST requests must run outside JTA.
- TradingCoordinator only guarantees serialization
  within one WildFly instance.
- Global atomicity with the external Trading Service
  is not guaranteed.

The architecture represents the agreed target design,
not a verified implementation.

Technical configuration, internal method signatures,
cache implementation, and manual recovery
procedures must be verified during implementation.

## References

- [Three-Tier Architecture](../07-three-tier-architecture.md)
- [ER Diagram](../01-er-diagram.md)
- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [DTO Class Diagram](../03-dto-class-diagram.md)
- [Services and Repositories](../04-services-repositories.md)
- [Roles and Authentication](../05-roles-authentication.md)
- [Sequence Diagrams](../06-sequence-diagrams.md)
- [Open Issues](../OPEN_ISSUES.md)
