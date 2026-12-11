
# Open Issues

This document tracks unresolved technical questions
and implementation tasks related to the current
target architecture.

## 1. ER Model and JPA

- [ ] Define the final list of supported CountryCode values.
- [ ] Verify entity mappings against the existing H2 schema.
- [ ] Verify IDENTITY generation and composite primary keys.
- [ ] Verify @MapsId mappings.
- [ ] Verify foreign keys, unique constraints, and Bean Validation.
- [ ] Verify automatic Depot creation and transaction rollback.
- [ ] Verify Optimistic Locking with @Version.
- [x] Choose DECIMAL(19,8) for prices, DECIMAL(19,2) for amounts, and int for share quantities.
- [ ] Verify external price precision, HALF_UP rounding, and quantity overflow handling.

References:
- [ER Diagram](01-er-diagram.md)
- [JPA Class Diagram](02-jpa-class-diagram.md)

## 2. DTOs and SOAP Compatibility

- [x] Verify the existing common module structure (source review).
- [x] Preserve the existing six-field StockDTO contract.
- [ ] Make WSDL/XSD imports self-contained and verify SOAP endpoint configuration.
- [ ] Define the location of shared enumerations.
- [ ] Verify JAXB serialization and required annotations.
- [ ] Verify BigDecimal, Long, Enum, and List serialization.
- [ ] Verify compatibility with existing SOAP and REST contracts.
- [ ] Verify WSDL generation and client compatibility.

Reference:
- [DTO Class Diagram](03-dto-class-diagram.md)

## 3. Services and Repositories

- [x] Compare the target service structure with existing Java classes (source review).
- [x] Identify existing Bean and BeanImpl names in the source snapshot.
- [ ] Align final SOAP operation names and namespaces with the target design.
- [ ] Define the required repository method signatures.
- [ ] Define the final prepareTrade method signature.
- [ ] Define the final saveTradeResult method signature.
- [ ] Define the return types of completeTrade in both trading EJBs.
- [ ] Define CMT rollback policy and verify calls through injected EJB proxies (no self-invocation).
- [ ] Verify EJB dependency injection.
- [ ] Verify REQUIRED, REQUIRES_NEW, MANDATORY,
  and NOT_SUPPORTED transaction boundaries.

Reference:
- [Services and Repositories](04-services-repositories.md)

## 4. Roles and Authentication

- [ ] Configure the WildFly Elytron JDBC Realm.
- [ ] Verify BCrypt hash format and compatibility (modular crypt vs separate hash/salt/cost columns).
- [ ] Align legacy security-domain configuration, role names, and MD5 property-realm scaffolding with the target security design.
- [ ] Configure the Elytron Role Decoder.
- [ ] Configure HTTP Basic Authentication for SOAP endpoints.
- [ ] Verify the EJB Security Context.
- [ ] Configure HTTPS and server certificates.
- [ ] Configure client certificate trust.
- [ ] Define the initial login verification mechanism.
- [ ] Define how the Swing Client retrieves user roles.
- [ ] Define protection against brute-force attacks.
- [ ] Verify logout and credential cleanup.
- [ ] Verify authentication and authorization error handling.
- [ ] Test access restrictions for EMPLOYEE and CUSTOMER.
- [ ] Verify that customers cannot access another customer's depot.
- [ ] Verify that credentials are not written to logs or files.

Reference:
- [Roles and Authentication](05-roles-authentication.md)

## 5. Stock Information and Cache

- [ ] Define the stock cache expiration time.
- [x] Choose REQUIRED for depot reads and quote/cache updates; NOT_SUPPORTED for the REST adapter.
- [ ] Verify the chosen transaction boundaries at runtime, including suspension and resumption.
- [x] Choose DepotService → StockService → StockExchangeManager.
- [ ] Verify internal quote invocation, authorization, and cache update implementation.
- [ ] Review existing StockExchangeManager lock modes for market-data requests.
- [ ] Define handling of missing stock quotes.
- [ ] Verify compatibility with TradingResponseMapper.

References:
- [Services and Repositories](04-services-repositories.md)
- [Sequence Diagrams](06-sequence-diagrams.md)

## 6. Trading and Transaction Recovery

- [ ] Verify the external Buy and Sell response format.
- [ ] Verify that the returned price represents the price per share.
- [ ] Verify client-side UUID requestId generation and reuse, including retention across retries/restarts; define storage length.
- [ ] Verify duplicate request detection and parameter validation.
- [ ] Verify Singleton WRITE Lock behavior.
- [ ] Verify the three independent local trading transactions.
- [ ] Verify rollback behavior after local transaction failures.
- [ ] Define handling of execution prices exceeding available funds.
- [ ] Define the manual recovery procedure for PENDING transactions.
- [x] Choose internal TradingCoordinator.completeTrade(Long tradeId) for EXECUTED recovery without repeating REST.
- [ ] Define authorized invocation, transition guards, return type, and recovery audit/logging.
- [ ] Define how to investigate ambiguous PENDING crash windows before or after the POST.
- [ ] Define the manual investigation procedure for UNKNOWN transactions.
- [ ] Verify which external API errors guarantee rejection.
- [x] Choose global blocking for all customers while any trade is PENDING, EXECUTED, or UNKNOWN.
- [ ] Verify global blocking at runtime.
- [x] Choose proportional average-cost reduction for partial sales and position deletion after full sales.
- [ ] Verify BUY cost accumulation, Bank.volume direction, and SELL accounting in T3.
- [ ] Verify that uncertain trades are never automatically repeated.
- [ ] Test recovery after a WildFly restart.

Reference:
- [Sequence Diagrams](06-sequence-diagrams.md)

## 7. Architecture and Deployment

- [x] Verify the existing Maven module structure (source review).
- [ ] Define persistent H2 provisioning and initial Bank/Employee bootstrap.
- [ ] Verify EAR deployment on WildFly 28 with Java 17.
- [ ] Verify H2 datasource and persistence configuration.
- [ ] Verify communication between Swing and WildFly.
- [ ] Verify communication with the external Trading Service.
- [ ] Verify that external REST calls run outside JTA.
- [ ] Verify persistence of trading records after server restart.

Reference:
- [Three-Tier Architecture](07-three-tier-architecture.md)

## 8. Documentation and Team Review

- [x] Compare the original target diagrams with the integration source snapshot (Codex audit).
- [ ] Verify the revised target against the implemented code after implementation.
- [x] Perform static Mermaid fence/syntax review (no renderer).
- [ ] Validate all Mermaid blocks with an actual renderer.
- [x] Validate relative documentation links.
- [x] Identify differences between the target architecture
  and the existing implementation (Codex audit).
- [ ] Track the revised documentation in Git after team review.
- [ ] Review the target architecture with the project team.
- [ ] Confirm team approval before changing the implementation.

## Known Architectural Limitations

The following limitations are accepted design decisions,
not unresolved implementation tasks.

- Single WildFly instance.
- No automatic compensation.
- No reservation mechanism.
- No EJB Timer.
- No PESSIMISTIC_WRITE locking.
- No guaranteed global atomicity with the external
  Trading Service.
- No automatic retry of trading requests with an
  uncertain execution outcome.
- The external Trading API does not document a
  transaction status endpoint.

## Status

The documentation describes the target architecture.
Design decisions marked complete are not claims of completed implementation. Source-review checks refer to the supplied integration snapshot. Implementation and runtime verification are pending; team approval is not confirmed.

- [Documentation Index](README.md)
