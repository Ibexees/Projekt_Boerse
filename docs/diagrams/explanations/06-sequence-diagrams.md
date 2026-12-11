
# Sequence Diagrams — Explanation

## Purpose

The sequence diagrams describe the interactions between
users, Services, Repositories, the database, and the
external Trading Service.

Thirteen operations are represented by six sequence
diagrams organized into five functional groups.

## Components

| Group | Operations |
|---|---|
| Customer Management | Create Customer, Find by ID, Find by Name |
| Bank Management | Get Bank Volume |
| Depot Management | Employee Depot, Customer Depot |
| Stock Information | Search, Quote, History |
| Trading | Employee Buy/Sell, Customer Buy/Sell |

### Customer Management

CustomerService handles customer creation and search
operations.

Customer creation includes:

1. Validate input data.
2. Verify username uniqueness.
3. Hash the password using BCrypt.
4. Persist Address, Person, PersonRole, Customer, and Depot.
5. Return the CustomerDTO from the bean.
6. The container completes the REQUIRED transaction before the successful response is delivered to the caller.

All five entities are persisted within one REQUIRED
transaction.

A failure causes the entire transaction to roll back.

Customer search supports:

| Method | Return Type |
|---|---|
| findCustomerByNumber | CustomerDTO |
| findCustomersByName | List<CustomerDTO> |

Both operations are restricted to EMPLOYEE.

The external Trading Service is not involved.

### Bank Management

BankService retrieves the bank volume through
BankRepository.

The getBankVolume() method returns BigDecimal.

Only EMPLOYEE can access this operation.

There are no public methods for modifying bank volume.

### Depot Management

Two operations provide access to customer portfolios:

| Method | Role |
|---|---|
| getDepotStatus(customerId) | EMPLOYEE |
| getMyDepotStatus() | CUSTOMER |

For customer operations, CurrentUserService resolves
the customerId from the authenticated user.

Both methods share the same portfolio calculation logic.

DepotService uses REQUIRED to load depot data and stock positions.

Quotes follow DepotService → StockService → StockExchangeManager.
StockService quote uses REQUIRED and joins the depot transaction.
StockExchangeManager uses NOT_SUPPORTED, suspending the transaction while REST runs. The transaction resumes after REST; the cache is updated before portfolio calculation. The container completes the transaction at the outer EJB boundary.

DepotService calculates position values and total
portfolio values before returning DepotStatusDTO.

### Stock Information

StockService provides three operations:

| Method | Return Type |
|---|---|
| searchStock | List<StockDTO> |
| quoteStock | StockDTO |
| getStockHistory | List<StockDTO> |

Both EMPLOYEE and CUSTOMER can access these operations.

StockExchangeManager communicates with the external
Trading Service through REST.

TradingResponseMapper converts external responses
into DTOs.

For a single stock quote, StockService passes a list
containing one symbol to StockExchangeManager.quote().

External REST calls run through NOT_SUPPORTED StockExchangeManager.
Quote uses REQUIRED and updates Stock.price and cacheTime after REST returns. It joins the DepotService transaction when called from that service. Search and history do not require a database transaction. No additional EJB is introduced.

### Trading

All Buy and Sell operations use TradingCoordinator.

| Method | Role |
|---|---|
| buyStock | EMPLOYEE |
| sellStock | EMPLOYEE |
| buyStockForMe | CUSTOMER |
| sellStockForMe | CUSTOMER |

The customerId for personal trading operations is
resolved on the server.

TradingCoordinator uses Singleton with WRITE Lock
to serialize trading operations.

### Local Trading Transactions

| Transaction | Method | Responsibility |
|---|---|---|
| T1 | prepareTrade | Validate the request and persist PENDING. |
| T2 | saveTradeResult | Persist the external execution result. |
| T3 | completeTrade | Update Bank, StockPosition, and COMPLETED atomically. |

Each transaction uses REQUIRES_NEW through a separate
TradingTransactionService EJB.

The external REST operation takes place between
T1 and T2, outside JTA.

### Transaction States

| State | Description |
|---|---|
| PENDING | Trading request has been persisted. |
| EXECUTED | External execution and its price have been confirmed. |
| COMPLETED | External execution and local database updates are complete. |
| FAILED | External rejection has been definitively established. |
| UNKNOWN | The external execution outcome is uncertain. |

### Error Handling

If T1 fails, no external trading request is sent.

If the external Trading Service confirms rejection,
the transaction is marked FAILED.

If a timeout or communication error makes the execution
outcome uncertain, the transaction is marked UNKNOWN.

If the external result cannot be persisted in T2,
the transaction remains PENDING until manual investigation.

If T3 fails, its local database changes are rolled back.
The transaction remains EXECUTED.

An EXECUTED transaction can be completed manually
through the internal TradingCoordinator.completeTrade(Long tradeId) method, delegating to T3 without repeating the external trading request. Its invocation mechanism and authorized role remain open.

A crash after T1 commits but before the POST and a crash after the POST but before T2 commits are indistinguishable from the local PENDING record alone. PENDING and UNKNOWN must be investigated without automatically resending the trade.

### Sell Accounting

For a partial sale, reduce investedValue proportionally using average acquisition cost:

`remainingInvestedValue = oldInvestedValue × remainingQuantity / oldQuantity`

Round to two decimal places using HALF_UP. Delete StockPosition after a full sale. Apply these changes atomically in T3. The direction of Bank.volume changes and detailed BUY accounting remain open for verification.

### Idempotency

Every trading request includes a unique requestId.

The requestId is generated by the client once per logical
trading operation and reused for retries.

The server checks existing transactions, request
parameters, and authorization.

Only a newly persisted PENDING transaction may initiate
an external trading request.

A duplicate request returns the existing transaction
status or is rejected if its parameters do not match.

## Design Decisions

| Decision | Reason |
|---|---|
| Six diagrams for thirteen operations | Reduces duplication. |
| Shared customer search sequence | Both search operations use the same service and repository. |
| Atomic customer creation | Prevents incomplete customer records. |
| Separate employee and customer methods | Enforces role-based access control. |
| Shared depot calculation | Avoids duplicated portfolio logic. |
| Existing StockExchangeManager | Reuses the REST implementation. |
| REST outside JTA | Suspends an existing read/cache transaction; trading REST calls run between independent local transactions. |
| Three independent trading transactions | Separates request persistence, external results, and local completion. |
| Singleton with WRITE Lock | Serializes trading operations within one WildFly instance. |
| Unique requestId | Prevents duplicate external trading requests. |
| Explicit transaction states | Supports failure handling and manual recovery. |

## Constraints

- Client communication uses SOAP over HTTPS.
- Authentication uses HTTP Basic Authentication
  and WildFly Elytron.
- Authorization is enforced through @RolesAllowed.
- Repositories require an active local transaction.
- External REST requests run outside JTA.
- Trading supports only one WildFly instance.
- Unresolved PENDING, EXECUTED, or UNKNOWN transactions
  globally block new trading operations for all customers.
- UNKNOWN trades must not be automatically repeated.
- No automatic compensation.
- No reservation mechanism.
- No EJB Timer.
- No PESSIMISTIC_WRITE locking.
- Global atomicity with the external Trading Service
  is not guaranteed.

The diagrams represent logical execution sequences.
Not every internal method or error branch is shown.

Exact internal method signatures, CMT rollback behavior, cache implementation, and manual recovery procedures must be verified during implementation.

## References

- [Sequence Diagrams](../06-sequence-diagrams.md)
- [Services and Repositories](../04-services-repositories.md)
- [DTO Class Diagram](../03-dto-class-diagram.md)
- [Roles and Authentication](../05-roles-authentication.md)
- [Open Issues](../OPEN_ISSUES.md)
