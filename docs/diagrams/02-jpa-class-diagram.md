
# JPA Class Diagram

```mermaid
classDiagram
direction TB

class Address {
    <<Entity>>
    -Long addressId
    -CountryCode countryCode
    -String city
    -String street
    -String number
}
class Person {
    <<Entity>>
    -Long personId
    -String username
    -Address address
    -String passwordHash
    -String firstName
    -String lastName
}
class Customer {
    <<Entity>>
    -Long customerId
    -Person person
}
class Employee {
    <<Entity>>
    -Long personId
    -Person person
    -String department
}
class PersonRole {
    <<Entity>>
    -PersonRoleId id
    -Person person
}
class PersonRoleId {
    <<Embeddable>>
    -Long personId
    -String role
    +equals(Object obj) boolean
    +hashCode() int
}
class Bank {
    <<Entity>>
    -Long bankId
    -BigDecimal volume
    -String name
    -Long version
}
class Depot {
    <<Entity>>
    -Long depotId
    -Customer customer
    -Bank bank
}
class StockPosition {
    <<Entity>>
    -StockPositionId id
    -Depot depot
    -Stock stock
    -int quantity
    -BigDecimal investedValue
    -Long version
}
class StockPositionId {
    <<Embeddable>>
    -Long depotId
    -String symbol
    +equals(Object obj) boolean
    +hashCode() int
}
class Stock {
    <<Entity>>
    -String symbol
    -String companyName
    -BigDecimal price
    -long marketCap
    -Instant cacheTime
}
class TradeTransaction {
    <<Entity>>
    -Long tradeId
    -String requestId
    -Depot depot
    -Stock stock
    -TradeType type
    -int quantity
    -BigDecimal price
    -TradeStatus status
    -Instant createdAt
    -Long version
}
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

Person "0..*" --> "1" Address : address
Customer "0..1" --> "1" Person : person
Employee "0..1" --> "1" Person : person
PersonRole "0..*" --> "1" Person : person
Depot "1" --> "1" Customer : customer
Depot "0..*" --> "1" Bank : bank
StockPosition "0..*" --> "1" Depot : depot
StockPosition "0..*" --> "1" Stock : stock
TradeTransaction "0..*" --> "1" Depot : depot
TradeTransaction "0..*" --> "1" Stock : stock
PersonRole *-- PersonRoleId : id
StockPosition *-- StockPositionId : id
Address ..> CountryCode
TradeTransaction ..> TradeType
TradeTransaction ..> TradeStatus
```

[Explanation](explanations/02-jpa-class-diagram.md)
