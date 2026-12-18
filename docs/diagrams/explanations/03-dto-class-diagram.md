
# DTO Class Diagram — Explanation

## Purpose

Data Transfer Objects (DTOs) define the data exchanged
between the Swing Client and the WildFly Server.

DTOs separate the SOAP interface from the internal
JPA persistence model and prevent direct exposure
of database entities.

## Components

| DTO | Responsibility |
|---|---|
| NewCustomerDTO | Transfers input data required to create a customer. |
| CustomerDTO | Returns customer information without sensitive credentials. |
| StockDTO | Transfers stock information and market prices. |
| TradeResultDTO | Returns the result and status of a trading operation. |
| StockPositionDTO | Represents a stock position within a customer depot. |
| DepotStatusDTO | Returns all stock positions and total depot values. |

### Supporting Types

| Type | Responsibility |
|---|---|
| CountryCode | Defines country codes used in customer addresses. |
| TradeStatus | Represents the current state of a trading transaction. |

CountryCode and TradeStatus are shared enumerations,
not additional DTOs.

AT, DE, and CH are example country codes.

### Trade Status

| Status | Description |
|---|---|
| PENDING | Trading request has been recorded. |
| EXECUTED | External execution has been confirmed. |
| COMPLETED | External execution and local database updates are complete. |
| FAILED | The trading request has definitively failed. |
| UNKNOWN | The external execution outcome is uncertain. |

## Design Decisions

| Decision | Reason |
|---|---|
| Separate NewCustomerDTO and CustomerDTO | Separates customer creation input from returned customer information. |
| Individual address attributes | Avoids parsing a combined address string. |
| Long for customerId; int for quantity | Consistent identifiers and compatibility with the REST trading API. |
| BigDecimal for prices and calculated monetary amounts | Avoids floating-point inaccuracies. |
| long for marketCapitalization | Preserves the existing REST contract. |
| TradeStatus in TradeResultDTO | Allows the client to display the transaction state. |
| List of StockPositionDTO in DepotStatusDTO | Returns the complete portfolio without exposing JPA entities. |
| Server-side value calculations | Keeps business logic out of the Swing Client. |
| No separate AddressDTO | Reduces the number of classes. |
| DTO mapping inside Services | Avoids unnecessary mapper classes. |
| Preserve TradingResponseMapper | Reuses the existing REST response mapping. |

### Existing StockDTO Contract

Preserve the existing `common.dto.StockDTO` without changing its Java implementation. It uses `@XmlAccessorType(XmlAccessType.FIELD)`, Serializable, a public no-argument constructor, and getters/setters.

| Field | Type |
|---|---|
| symbol | String |
| companyName | String |
| stockExchange | String |
| lastTradePrice | BigDecimal |
| lastTradeTime | long |
| marketCapitalization | long |

The DTO is shared by search, quote, and history. StockService maps lastTradePrice and marketCapitalization to the entity fields price and marketCap. The entity does not need to mirror every transport field.

### Data Mapping

Services convert JPA entities into DTOs before returning
data to the client.

The existing TradingResponseMapper handles responses
from the external Trading Service.

DepotService calculates current stock position values
and total depot values on the server.

### SOAP Compatibility

The proposed implementation uses standard Java classes
with public no-argument constructors, getters, and setters.

DTOs and shared enumerations should be accessible
through the common module without dependencies on
the EJB module.

The exact JAXB configuration must be verified
during implementation.

## Constraints

- NewCustomerDTO is used only as input for customer creation.
- Passwords must never be returned or logged.
- CustomerDTO must not contain password, passwordHash,
  or personId.
- StockDTO does not expose the internal cacheTime.
- No direct transfer of JPA entities to the client.
- No Lombok or additional DTO mapper classes.
- TradeResultDTO.pricePerShare and totalValue may be null
  when the execution price has not been confirmed.
- Buy and Sell requests include a requestId for local
  idempotency.
- Monetary calculations are performed on the server.
- Shared DTOs and enumerations must remain compatible
  with the SOAP and REST contracts.

## References

- [DTO Class Diagram](../03-dto-class-diagram.md)
- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [Services and Repositories](../04-services-repositories.md)
- [Open Issues](../OPEN_ISSUES.md)
