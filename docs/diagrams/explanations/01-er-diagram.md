
# Entity Relationship Diagram — Explanation

## Purpose

The ER diagram defines the target database model of the
Finance Bank application, including users, roles, customer
depots, stocks, and trading transactions.

## Components

| Entity | Responsibility |
|---|---|
| Address | Stores address information. |
| Person | Stores personal data and authentication credentials. |
| Customer | Represents a bank customer. |
| Employee | Represents a bank employee. |
| PersonRole | Assigns security roles to a person. |
| Bank | Stores the available financial volume of the bank. |
| Depot | Represents a customer's stock portfolio. |
| StockPosition | Stores the quantity and invested value of a stock within a depot. |
| Stock | Stores stock information and cached market prices. |
| TradeTransaction | Records trading requests, execution results, and transaction states. |

### Supporting Types

| Type | Description |
|---|---|
| CountryCode | Enumeration of country codes. |
| Roles | Constants for EMPLOYEE and CUSTOMER. |
| TradeType | BUY or SELL. |
| TradeStatus | Represents the state of a trading transaction. |

The supporting types are not separate database tables.

AT, DE, and CH are example country codes.

## Design Decisions

| Decision | Reason |
|---|---|
| Separate customerId from personId | Direct customer lookup by customerId. |
| Unique Person.username | Prevents duplicate usernames. |
| Store passwordHash | Avoids storing plaintext passwords. |
| Store roles as strings | Consistent role names through the Roles constants class. |
| Composite key in PersonRole | Prevents duplicate role assignments. |
| One Depot per Customer | Simplifies portfolio management. |
| Automatic Depot creation | Ensures that every customer has a depot. |
| Composite key in StockPosition | Prevents duplicate stock positions within a depot. |
| BigDecimal for prices and calculated monetary amounts | Avoids binary floating-point inaccuracies. |
| long for Stock.marketCap | Preserves the integral market capitalization representation of the REST contract. |
| int for share quantities | Matches the existing trading REST API. |
| Instant for timestamps | Simplifies timestamp and cache management. |
| Version fields | Enable Optimistic Locking and prevent lost updates. |
| TradeTransaction entity | Supports transaction tracking, idempotency, and manual recovery. |
| Unique requestId | Prevents repeated execution of the same trading request. |

### Primary Keys

Generated numeric identifiers use IDENTITY.

Employee uses the personId as its primary key and
foreign key.

PersonRole and StockPosition use composite primary keys.

Stock uses its externally provided symbol as its primary key.

### Monetary Values

| Attribute | Database Type |
|---|---|
| Bank.volume | DECIMAL(19,2) |
| StockPosition.investedValue | DECIMAL(19,2) |
| Stock.price | DECIMAL(19,8) |
| TradeTransaction.price | DECIMAL(19,8) |

Rounding mode: HALF_UP.

Execution prices are stored with up to eight decimal places.
The maximum precision returned by the external API still needs verification.
Total transaction values are calculated from the stored
price and quantity, then rounded to two decimal places.

## Constraints

- Foreign keys are mandatory.
- Customer.personId must be unique.
- Depot.customerId must be unique.
- TradeTransaction.requestId is mandatory and unique.
- Customer and Depot are created within one transaction.
- TradeTransaction.price may be null before confirmation.
- Passwords must never be stored in plaintext.
- Entity relationships are unidirectional.
- No Cascade operations or Lombok.
- EAGER fetching is used initially.
- Trading uses one TradingCoordinator Singleton.
- No automatic compensation, reservation, EJB Timer,
  or PESSIMISTIC_WRITE locking.
- Global atomicity with the external Trading Service
  is not guaranteed.
- PENDING, EXECUTED, or UNKNOWN trades globally block new
  trading operations for all customers until resolved.
- Trades with an uncertain execution outcome must not
  be automatically repeated.

## References

- [ER Diagram](../01-er-diagram.md)
- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [Open Issues](../OPEN_ISSUES.md)
