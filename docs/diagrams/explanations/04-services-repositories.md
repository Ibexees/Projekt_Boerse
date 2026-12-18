
# Services and Repositories — Explanation

## Purpose

The service layer manages business logic, authorization,
transaction boundaries, and communication with the
external Trading Service.

Repositories provide access to persistent data through
JPA and EntityManager.

## Components

### Services

| Service | Responsibility |
|---|---|
| CustomerService | Creates and searches for customers. |
| BankService | Returns the current bank volume. |
| DepotService | Retrieves portfolios and calculates their values. |
| StockService | Provides stock information and trading operations. |
| CurrentUserService | Identifies the authenticated user and customer. |
| TradingCoordinator | Coordinates and serializes trading operations. |
| TradingTransactionService | Executes independent local trading transactions. |
| StockExchangeManager | Communicates with the external Trading Service through REST. |

### Repositories

| Repository | Responsibility |
|---|---|
| PersonRepository | Finds users by username. |
| CustomerRepository | Creates customers and searches by ID, name, or username. |
| BankRepository | Retrieves the bank entity. |
| DepotRepository | Retrieves a customer's depot. |
| StockRepository | Retrieves, persists, and updates stocks. |
| StockPositionRepository | Retrieves and persists stock positions using composite keys. |
| TradeTransactionRepository | Retrieves and persists trades and checks unresolved transactions. |

All repositories use:

- @Stateless
- @PersistenceContext
- EntityManager
- @TransactionAttribute(MANDATORY)

Changes to managed entities are persisted through JPA
within the active transaction.

Separate update methods are not necessarily required.

### Transaction Management

| Component | Transaction Strategy |
|---|---|
| CustomerService | REQUIRED |
| BankService | REQUIRED |
| DepotService | REQUIRED for reading positions and calculating portfolio values; quotes through StockService. |
| StockService | Search/history without JTA; quote and cache update REQUIRED. REST calls through StockExchangeManager suspend the active transaction. |
| CurrentUserService | Database lookup within a local transaction. |
| TradingCoordinator | NOT_SUPPORTED |
| TradingTransactionService | REQUIRES_NEW |
| StockExchangeManager | NOT_SUPPORTED; suspends an existing transaction during REST. |
| Repositories | MANDATORY |

DepotService calls StockService, which calls StockExchangeManager.
Quote joins an existing REQUIRED transaction or starts one, retrieves the external quote via NOT_SUPPORTED, then updates Stock.price and cacheTime after the transaction resumes. No additional EJB is required. The suspended transaction remains unfinished while REST is running.

### Trading Transactions

| Transaction | Method | Responsibility |
|---|---|---|
| T1 | prepareTrade | Validates trading conditions and persists PENDING. |
| T2 | saveTradeResult | Persists the execution result and transaction status. |
| T3 | completeTrade | Updates Bank, StockPosition, and COMPLETED atomically. |

Each transaction runs independently through
TradingTransactionService.

TradingCoordinator uses:

- @Singleton
- @Lock(WRITE)
- @TransactionAttribute(NOT_SUPPORTED)

The external REST request is executed outside
the local database transactions.

### Authorization

| Operation | Required Role |
|---|---|
| Create and search customers | EMPLOYEE |
| Get bank volume | EMPLOYEE |
| Get depot by customerId | EMPLOYEE |
| Get own depot | CUSTOMER |
| Search, quote, and stock history | EMPLOYEE or CUSTOMER |
| Buy or sell for a customer | EMPLOYEE |
| Buy or sell for oneself | CUSTOMER |

CurrentUserService obtains the authenticated username
from SessionContext.getCallerPrincipal().getName().

The customerId for personal operations is resolved
on the server.

Internal services and repositories are not exposed
as SOAP endpoints.

## Design Decisions

| Decision | Reason |
|---|---|
| Separate Services and Repositories | Separates business logic from database access. |
| Customer search returns a list | Customer names are not unique. |
| BigDecimal for bank volume | Ensures precise monetary calculations. |
| Read-only public BankService | Prevents changes outside trading operations. |
| Separate employee and customer methods | Enforces role-based access control. |
| CurrentUserService | Prevents customers from selecting another customer's ID. |
| Shared TradingCoordinator | Avoids duplicated Buy and Sell logic. |
| Singleton with WRITE lock | Serializes trading operations within one WildFly instance. |
| Separate TradingTransactionService | Enables independent local transactions through EJB. |
| Unique requestId | Provides local idempotency. |
| Existing StockExchangeManager | Reuses the existing REST implementation. |
| Seven Repositories | Avoids unnecessary repository classes. |
| MANDATORY for Repositories | Requires Services to define transaction boundaries. |

### Customer Creation

CustomerService creates a customer within one
REQUIRED transaction.

CustomerRepository explicitly persists:

1. Address
2. Person
3. PersonRole
4. Customer
5. Depot

The transaction is rolled back if an operation fails.

Separate AddressRepository, PersonRoleRepository,
and EmployeeRepository classes are not required.

## Constraints

- Only one WildFly instance is supported.
- All trading operations use TradingCoordinator.
- No GenericRepository or additional repository interfaces.
- No external REST calls inside local trading transactions.
- No automatic compensation.
- No reservation mechanism.
- No EJB Timer.
- No PESSIMISTIC_WRITE locking.
- PENDING, EXECUTED, or UNKNOWN trades globally block new trades for all customers.
- Repeated requestId values must not trigger another
  external trading operation.
- UNKNOWN transactions must not be automatically repeated.
- Confirmed but incomplete EXECUTED trades use the internal
  TradingCoordinator.completeTrade(Long tradeId) method, which delegates to T3 without REST.
- PENDING and UNKNOWN require manual investigation.
- Global atomicity with the external Trading Service
  is not guaranteed.

The prepareTrade() and saveTradeResult() methods
in the diagram are placeholders for their final signatures.

Internal dependencies represent the target architecture.
Actual Bean names, repository methods, CMT rollback behavior, cache transaction implementation, and SOAP contracts must be verified during implementation. The recovery method return type, invocation mechanism, and authorized role remain open. Independent trading transactions must use the injected EJB proxy, not self-invocation.

## References

- [Services and Repositories](../04-services-repositories.md)
- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [DTO Class Diagram](../03-dto-class-diagram.md)
- [Roles and Authentication](../05-roles-authentication.md)
- [Sequence Diagrams](../06-sequence-diagrams.md)
- [Open Issues](../OPEN_ISSUES.md)
