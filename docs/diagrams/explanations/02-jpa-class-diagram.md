
# JPA Class Diagram — Explanation

## Purpose

The JPA Class Diagram defines the target persistence model
of the Finance Bank application.

It maps the ER model to Java entities using Jakarta
Persistence and defines associations, primary keys,
constraints, and persistence responsibilities.

## Components

| Component | Quantity | Responsibility |
|---|---:|---|
| Entity | 10 | Persistent database objects. |
| Embeddable | 2 | Composite primary keys. |
| Enum | 3 | Predefined values. |
| Constants class | 1 | Security role names. |

### Primary Key Mapping

| Entity | Attribute | JPA Mapping |
|---|---|---|
| Address | addressId | @Id, @GeneratedValue(IDENTITY) |
| Person | personId | @Id, @GeneratedValue(IDENTITY) |
| Customer | customerId | @Id, @GeneratedValue(IDENTITY) |
| Employee | personId | @Id, @MapsId on person |
| PersonRole | id | @EmbeddedId |
| Bank | bankId | @Id, @GeneratedValue(IDENTITY) |
| Depot | depotId | @Id, @GeneratedValue(IDENTITY) |
| StockPosition | id | @EmbeddedId |
| Stock | symbol | @Id |
| TradeTransaction | tradeId | @Id, @GeneratedValue(IDENTITY) |

### Relationship Mapping

| Attribute | JPA Mapping | Join Column |
|---|---|---|
| Person.address | @ManyToOne | addressId |
| Customer.person | @OneToOne | personId |
| Employee.person | @OneToOne, @MapsId | personId |
| PersonRole.person | @ManyToOne, @MapsId("personId") | personId |
| Depot.customer | @OneToOne | customerId |
| Depot.bank | @ManyToOne | bankId |
| StockPosition.depot | @ManyToOne, @MapsId("depotId") | depotId |
| StockPosition.stock | @ManyToOne, @MapsId("symbol") | symbol |
| TradeTransaction.depot | @ManyToOne | depotId |
| TradeTransaction.stock | @ManyToOne | symbol |

### Composite Keys

PersonRoleId:
- Long personId
- String role

StockPositionId:
- Long depotId
- String symbol

Both classes use:
- @Embeddable
- Serializable
- Public no-argument constructor
- equals()
- hashCode()

### Column Mapping

| Attribute | Mapping |
|---|---|
| Person.username | @NotBlank, unique, not null |
| Person.passwordHash | Not null |
| Person.firstName | Not null |
| Person.lastName | Not null |
| Address.countryCode | EnumType.STRING, not null |
| Bank.volume | DECIMAL(19,2), not null |
| StockPosition.investedValue | DECIMAL(19,2), not null |
| StockPosition.quantity | int (Integer permitted if needed), not null |
| TradeTransaction.quantity | int (Integer permitted if needed), not null |
| Stock.price | DECIMAL(19,8), not null |
| Stock.cacheTime | Instant |
| TradeTransaction.requestId | Unique, not null |
| TradeTransaction.type | EnumType.STRING, not null |
| TradeTransaction.status | EnumType.STRING, not null |
| TradeTransaction.price | DECIMAL(19,8), nullable before confirmation |
| TradeTransaction.createdAt | Instant |

### Optimistic Locking

The following entities use @Version:

- Bank
- StockPosition
- TradeTransaction

The version fields protect against conflicting concurrent
updates.

## Design Decisions

| Decision | Reason |
|---|---|
| JPA object references instead of separate foreign key fields | Simplifies entity navigation. |
| IDENTITY generation | Uses database-generated numeric identifiers. |
| @MapsId | Supports shared and composite primary keys. |
| @EmbeddedId | Prevents duplicate role assignments and stock positions. |
| Unidirectional associations | Reduces mapping complexity. |
| No Cascade | Allows explicit control over persistence operations. |
| EnumType.STRING | Stores readable enum values. |
| BigDecimal | Ensures precise monetary calculations. Stock.marketCap remains long for REST compatibility. |
| Instant | Simplifies timestamp handling. |
| @Version | Enables Optimistic Locking. |
| Standard Java classes | Avoids additional Lombok dependencies. |

### Entity Methods and Responsibilities

Entities contain fields, constructors, getters, and setters.
Business logic and database queries belong to Services
and Repositories.

| Operation | Responsible Component |
|---|---|
| Check whether a username exists | PersonRepository |
| Find and update personal attributes | Getters and setters |
| Check available bank volume | TradingTransactionService |
| Update bank volume | TradingTransactionService |
| Calculate depot status and value | DepotService |
| Update stock positions | TradingTransactionService |
| Find stock positions | StockPositionRepository |
| Calculate current stock position value | DepotService |
| Retrieve invested value | StockPosition getter |
| Update stock prices and cache | StockService |

Current stock position value is calculated from the
stock price multiplied by the quantity.

Calculated values are not stored separately in the database.

## Constraints

- Entities require a public or protected no-argument
  constructor.
- Primary keys must not be changed after persistence.
- Version fields are managed by JPA.
- All associations use optional=false.
- Customer.person and Depot.customer must be unique.
- No bidirectional collections.
- No Cascade operations.
- EAGER fetching is used initially.
- Customer and Depot are created in one JTA transaction.
- Bean Validation is applied where appropriate.
- Monetary amounts use HALF_UP rounding to two decimal
  places; prices are stored with up to eight decimal places.
  External execution precision still needs verification.
- No additional fields or dependencies without agreement.
- No automatic compensation, reservation, EJB Timer,
  or PESSIMISTIC_WRITE locking.
- Global atomicity with the external Trading Service
  is not guaranteed.

## References

- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [ER Diagram](../01-er-diagram.md)
- [Services and Repositories](../04-services-repositories.md)
- [Open Issues](../OPEN_ISSUES.md)
