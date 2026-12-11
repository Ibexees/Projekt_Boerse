
# Services and Repositories

```mermaid
classDiagram
direction TB

class CustomerService {
    <<EJB>>
    +createCustomer(NewCustomerDTO data) CustomerDTO
    +findCustomerByNumber(Long customerId) CustomerDTO
    +findCustomersByName(String name) List~CustomerDTO~
}
class BankService {
    <<EJB>>
    +getBankVolume() BigDecimal
}
class DepotService {
    <<EJB>>
    +getDepotStatus(Long customerId) DepotStatusDTO
    +getMyDepotStatus() DepotStatusDTO
}
class StockService {
    <<EJB>>
    +searchStock(String query) List~StockDTO~
    +quoteStock(String symbol) StockDTO
    +getStockHistory(String symbol) List~StockDTO~
    +buyStock(Long customerId, String symbol, int quantity, String requestId) TradeResultDTO
    +sellStock(Long customerId, String symbol, int quantity, String requestId) TradeResultDTO
    +buyStockForMe(String symbol, int quantity, String requestId) TradeResultDTO
    +sellStockForMe(String symbol, int quantity, String requestId) TradeResultDTO
}
class CurrentUserService {
    <<LocalEJB>>
    +getCurrentUsername() String
    +getCurrentCustomerId() Long
}
class TradingCoordinator {
    <<SingletonEJB>>
    +executeTrade(Long customerId, String symbol, int quantity, TradeType type, String requestId) TradeResultDTO
    +completeTrade(Long tradeId)
}
class TradingTransactionService {
    <<LocalEJB>>
    +prepareTrade()
    +saveTradeResult()
    +completeTrade(Long tradeId)
}
class StockExchangeManager {
    <<SingletonEJB>>
    +search(String partOfCompanyName) List~StockDTO~
    +quote(List~String~ symbols) List~StockDTO~
    +history(String symbol) List~StockDTO~
    +buy(String symbol, int quantity) BigDecimal
    +sell(String symbol, int quantity) BigDecimal
}
class PersonRepository {
    <<Repository>>
}
class CustomerRepository {
    <<Repository>>
    +findById(Long customerId) Customer
}
class BankRepository {
    <<Repository>>
}
class DepotRepository {
    <<Repository>>
}
class StockRepository {
    <<Repository>>
}
class StockPositionRepository {
    <<Repository>>
}
class TradeTransactionRepository {
    <<Repository>>
}

CustomerService ..> PersonRepository
CustomerService ..> CustomerRepository
CustomerService ..> BankRepository
BankService ..> BankRepository
DepotService ..> CurrentUserService
DepotService ..> DepotRepository
DepotService ..> StockPositionRepository
DepotService ..> StockService
CurrentUserService ..> CustomerRepository
StockService ..> CurrentUserService
StockService ..> StockExchangeManager
StockService ..> StockRepository
StockService ..> TradingCoordinator
TradingCoordinator ..> TradingTransactionService
TradingCoordinator ..> StockExchangeManager
TradingTransactionService ..> CustomerRepository
TradingTransactionService ..> DepotRepository
TradingTransactionService ..> BankRepository
TradingTransactionService ..> StockRepository
TradingTransactionService ..> StockPositionRepository
TradingTransactionService ..> TradeTransactionRepository
```

[Explanation](explanations/04-services-repositories.md)
