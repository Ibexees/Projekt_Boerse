
# Sequence Diagrams

## 1. Customer Management

### 1.1 Create Customer

```mermaid
sequenceDiagram
    actor E as Employee
    participant S as CustomerService
    participant R as CustomerRepository
    participant D as H2

    E->>S: createCustomer(data)
    Note over S: Validation + BCrypt
    S->>R: Save Customer
    R->>D: Persist Address, Person, PersonRole, Customer, Depot
    D-->>R: OK
    R-->>S: Customer
    Note over S: Container completes REQUIRED transaction on return
    S-->>E: CustomerDTO
```

### 1.2 Find Customer by ID or Name

```mermaid
sequenceDiagram
    actor E as Employee
    participant S as CustomerService
    participant R as CustomerRepository
    participant D as H2

    E->>S: Find by ID / Name
    S->>R: Find Customer
    R->>D: SELECT
    D-->>R: Result
    R-->>S: Customer(s)
    S-->>E: CustomerDTO / List
```

## 2. Bank Management

```mermaid
sequenceDiagram
    actor E as Employee
    participant S as BankService
    participant R as BankRepository
    participant D as H2

    E->>S: getBankVolume()
    S->>R: Get Bank
    R->>D: SELECT
    D-->>R: Bank
    R-->>S: Bank
    S-->>E: BigDecimal
```

## 3. Depot Management

```mermaid
sequenceDiagram
    actor U as Employee / Customer
    participant S as DepotService
    participant C as CurrentUserService
    participant R as Repositories
    participant Q as StockService
    participant X as StockExchangeManager

    alt Employee
        U->>S: getDepotStatus(customerId)
    else Customer
        U->>S: getMyDepotStatus()
        S->>C: getCurrentCustomerId()
        C-->>S: customerId
    end

    S->>R: Load Depot and Positions
    R-->>S: Depot and Positions
    Note over S: REQUIRED transaction active
    loop Each stock requiring a quote
        S->>Q: quoteStock(symbol)
        Q->>X: quote(symbols)
        Note over X: NOT_SUPPORTED - transaction suspended
        X-->>Q: StockDTO List
        Note over Q: Transaction resumed - update cache
        Q-->>S: StockDTO
    end
    Note over S: Calculate depot value; container completes transaction on return
    S-->>U: DepotStatusDTO
```

## 4. Stock Information

```mermaid
sequenceDiagram
    actor U as Employee / Customer
    participant S as StockService
    participant M as StockExchangeManager
    participant X as Stock Exchange

    alt Search
        U->>S: searchStock(query)
        S->>M: search(query)
        M->>X: GET search
    else Quote
        U->>S: quoteStock(symbol)
        S->>M: quote(symbols)
        M->>X: GET quote
    else History
        U->>S: getStockHistory(symbol)
        S->>M: history(symbol)
        M->>X: GET history
    end

    X-->>M: JSON
    Note over M: TradingResponseMapper
    M-->>S: StockDTO List
    opt Quote
        Note over S: REQUIRED - update Stock cache after REST
    end
    S-->>U: StockDTO / List
```

## 5. Trading

```mermaid
sequenceDiagram
    actor U as Employee / Customer
    participant S as StockService
    participant C as TradingCoordinator
    participant T as TradingTransactionService
    participant M as StockExchangeManager
    participant X as Stock Exchange

    U->>S: Buy / Sell + requestId
    Note over S: Validate roles and customerId
    S->>C: executeTrade(...)
    C->>T: prepareTrade(...)
    Note over T: T1 - Validate, check global unresolved trades, persist PENDING
    T-->>C: Preparation result

    alt New trade successfully persisted
        C->>M: buy / sell
        M->>X: REST POST

        alt Successful execution
            X-->>M: Price
            M-->>C: BigDecimal
            C->>T: saveTradeResult(...)
            Note over T: T2 - EXECUTED, Commit
            T-->>C: EXECUTED
            C->>T: completeTrade(tradeId)

            alt T3 successful
                Note over T: Bank, StockPosition, COMPLETED, Commit
                T-->>C: COMPLETED
            else T3 failed
                Note over T: Rollback, status remains EXECUTED
                T-->>C: Error
            end

        else Error or timeout
            M-->>C: Error
            C->>T: saveTradeResult(...)
            Note over T: FAILED if rejection is confirmed, otherwise UNKNOWN
        end

    else Duplicate request or validation failed
        Note over C: No REST request, return existing status or reject
    end

    C-->>S: TradeResultDTO or Error
    S-->>U: TradeResultDTO or Error
```

Manual completion uses the internal `TradingCoordinator.completeTrade(Long tradeId)` entry point. It delegates to T3 only for a confirmed `EXECUTED` trade; no external POST is repeated. The invocation mechanism and authorized role remain open.

[Explanation](explanations/06-sequence-diagrams.md)
