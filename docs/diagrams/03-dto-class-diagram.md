
# DTO Class Diagram

```mermaid
classDiagram
direction TB

class NewCustomerDTO {
    <<DTO>>
    -String firstName
    -String lastName
    -CountryCode countryCode
    -String city
    -String street
    -String number
    -String username
    -String password
}
class CustomerDTO {
    <<DTO>>
    -Long customerId
    -String firstName
    -String lastName
    -CountryCode countryCode
    -String city
    -String street
    -String number
    -String username
}
class StockDTO {
    <<DTO>>
    -String symbol
    -String companyName
    -String stockExchange
    -BigDecimal lastTradePrice
    -long lastTradeTime
    -long marketCapitalization
}
class TradeResultDTO {
    <<DTO>>
    -String symbol
    -int quantity
    -BigDecimal pricePerShare
    -BigDecimal totalValue
    -TradeStatus status
}
class StockPositionDTO {
    <<DTO>>
    -String symbol
    -String companyName
    -int quantity
    -BigDecimal investedValue
    -BigDecimal currentValue
}
class DepotStatusDTO {
    <<DTO>>
    -Long customerId
    -List~StockPositionDTO~ positions
    -BigDecimal totalInvested
    -BigDecimal totalCurrent
}
class CountryCode {
    <<enumeration>>
    AT
    DE
    CH
}
class TradeStatus {
    <<enumeration>>
    PENDING
    EXECUTED
    COMPLETED
    FAILED
    UNKNOWN
}

NewCustomerDTO ..> CountryCode
CustomerDTO ..> CountryCode
TradeResultDTO ..> TradeStatus
DepotStatusDTO --> "0..*" StockPositionDTO : positions
```

[Explanation](explanations/03-dto-class-diagram.md)
