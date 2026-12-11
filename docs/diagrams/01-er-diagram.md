
# Entity Relationship Diagram

```mermaid
erDiagram
    Address ||--o{ Person : address
    Person ||--o| Customer : customer
    Person ||--o| Employee : employee
    Person ||--o{ PersonRole : roles
    Customer ||--|| Depot : depot
    Bank ||--o{ Depot : bank
    Depot ||--o{ StockPosition : positions
    Stock ||--o{ StockPosition : stock
    Depot ||--o{ TradeTransaction : trades
    Stock ||--o{ TradeTransaction : stock

    Address {
        Long addressId PK
        CountryCode countryCode
        String city
        String street
        String number
    }
    Person {
        Long personId PK
        String username UK
        Long addressId FK
        String passwordHash
        String firstName
        String lastName
    }
    Customer {
        Long customerId PK
        Long personId FK,UK
    }
    Employee {
        Long personId PK,FK
        String department
    }
    PersonRole {
        Long personId PK,FK
        String role PK
    }
    Bank {
        Long bankId PK
        BigDecimal volume
        String name
        Long version
    }
    Depot {
        Long depotId PK
        Long customerId FK,UK
        Long bankId FK
    }
    StockPosition {
        String symbol PK,FK
        Long depotId PK,FK
        int quantity
        BigDecimal investedValue
        Long version
    }
    Stock {
        String symbol PK
        String companyName
        BigDecimal price
        long marketCap
        Instant cacheTime
    }
    TradeTransaction {
        Long tradeId PK
        String requestId UK
        Long depotId FK
        String symbol FK
        TradeType type
        int quantity
        BigDecimal price
        TradeStatus status
        Instant createdAt
        Long version
    }
```

## Supporting Types

```mermaid
classDiagram
class CountryCode {
    <<enumeration>>
    AT
    DE
    CH
}
class Roles {
    +String EMPLOYEE$
    +String CUSTOMER$
}
class TradeType {
    <<enumeration>>
    BUY
    SELL
}
class TradeStatus {
    <<enumeration>>
    PENDING
    EXECUTED
    COMPLETED
    FAILED
    UNKNOWN
}
```

[Explanation](explanations/01-er-diagram.md)
