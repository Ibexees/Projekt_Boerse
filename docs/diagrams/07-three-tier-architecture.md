
# Three-Tier Architecture

## Architecture Diagram

```mermaid
flowchart TB
    subgraph C["Client Tier"]
        GUI["Java Swing GUI"]
        SOAP["SOAP Client"]
        GUI --> SOAP
    end

    subgraph L["Logic Tier - WildFly 28"]
        SEC["Elytron / HTTP Basic / RolesAllowed"]
        CS["CustomerService"]
        BS["BankService"]
        DS["DepotService"]
        SS["StockService"]
        CU["CurrentUserService"]
        TC["TradingCoordinator - Singleton"]
        TS["TradingTransactionService - REQUIRES_NEW"]
        R["Repositories - MANDATORY"]
        M["StockExchangeManager"]

        SEC --> CS
        SEC --> BS
        SEC --> DS
        SEC --> SS
        CS --> R
        BS --> R
        DS --> CU
        DS --> R
        DS --> SS
        SS --> CU
        SS --> TC
        SS --> M
        SS --> R
        CU --> R
        TC --> TS
        TC --> M
        TS --> R
    end

    subgraph D["Data Tier"]
        H["H2 Database - JPA Entities"]
    end

    subgraph E["External System"]
        X["Trading Service"]
    end

    SOAP <-->|SOAP / XML / HTTPS| SEC
    SEC <-->|JDBC Realm| H
    R <-->|JPA / JDBC| H
    M <-->|REST / JSON / HTTPS| X
```

## Deployment Diagram

```mermaid
flowchart LR
    subgraph PC["User Computer"]
        C["Java Swing Client"]
    end

    subgraph SERVER["Server - Single WildFly Instance"]
        W["WildFly 28 / Java 17 / EAR"]
        D["H2 Database"]
        W <-->|JPA / JDBC| D
    end

    subgraph EXT["External Server"]
        X["Trading Service"]
    end

    C <-->|SOAP / HTTPS| W
    W <-->|REST / HTTPS| X
```

[Explanation](explanations/07-three-tier-architecture.md)
