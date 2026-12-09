# DS Finance Bank – Setup and Startup Guide

## 1. Prerequisites

Make sure the following software is installed:

| Software | Version |
|---|---|
| Java JDK | 17 |
| WildFly | 28.0.1.Final |
| IntelliJ IDEA | Ultimate |
| Maven | Integrated or standalone |
| Git | Git Bash for Windows |
| Database | H2 |

Verify your Java installation:

```bash
java -version
```

---

## 2. Project Structure

Open the project in IntelliJ IDEA as a Maven project.

The project contains the following Maven modules and configuration files:

```text
Projekt_Boerse/
├── ds-finance-bank-client/
├── ds-finance-bank-common/
├── ds-finance-bank-ejb/
├── ds-finance-bank-ear/
├── ds-finance-bank-web/
├── docs/
│   ├── images/
│   └── setup.md
├── .env
├── .env.example
├── .gitignore
├── README.md
└── pom.xml
```

The `.env` file must be created locally and is not included in the repository.

### 2.1. Maven Modules

| Module | Responsibility |
|---|---|
| `ds-finance-bank-client` | Java Swing frontend and SOAP clients |
| `ds-finance-bank-common` | Shared DTOs and service interfaces |
| `ds-finance-bank-ejb` | BankServer, business logic and REST integration |
| `ds-finance-bank-ear` | Application packaging and deployment |
| `ds-finance-bank-web` | Web application module |

### 2.2. System Architecture

```text
Java Swing Client
        |
        | SOAP / HTTP
        |
        v
BankServer / WildFly
        |
        +----------------------+
        |                      |
        | JPA                  | REST / HTTPS
        v                      v
    H2 Database          Trading Service
```

The Swing client communicates exclusively with the BankServer.

The BankServer is responsible for communication with the external Trading Service and database access.

Database-backed business operations are not yet fully implemented.

### 2.3. Common Package Structure

```text
common/
├── dto/
│   ├── DepotStatusDTO.java
│   ├── StockDTO.java
│   └── StockPositionDTO.java
└── service/
    ├── DepotServiceBean.java
    └── StockServiceBean.java
```

DTOs and service interfaces are organized in separate packages.

The existing monetary fields use `BigDecimal` instead of `double`.

### 2.4. Frontend Package Structure

```text
net.froihofer.dsfinance.bank.client/
├── BankClient.java
├── service/
│   ├── DepotSoapClient.java
│   └── StockSoapClient.java
├── ui/
│   ├── MainFrame.java
│   ├── login/
│   │   └── LoginPanel.java
│   ├── customer/
│   │   └── CustomerPanel.java
│   └── employee/
│       └── EmployeePanel.java
```

The frontend is implemented using standard Java Swing without additional GUI libraries.

SOAP communication is separated from the graphical user interface.

---

## 3. WildFly Configuration

Extract WildFly to a local directory.

Example installation path:

```text
C:\tools\wildfly-28.0.1.Final
```

Adjust all paths in this guide according to your local installation.

### 3.1. Management User

If a WildFly management user has not been created yet, execute:

```bash
/c/tools/wildfly-28.0.1.Final/bin/add-user.bat
```

Select `Management User` and follow the instructions.

### 3.2. Start WildFly for Initial Configuration

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Open the WildFly Administration Console:

[http://localhost:9990](http://localhost:9990)

Log in using your management user credentials.

### 3.3. H2 Datasource Configuration

If the datasource does not exist, navigate to:

Configuration → Subsystems → Datasources & Drivers → Datasources

Create an H2 datasource with the following settings:

| Parameter | Value |
|---|---|
| Name | DsFinanceBankDS |
| JNDI Name | java:/datasources/DsFinanceBankDS |
| Driver | h2 |
| Connection URL | jdbc:h2:~/ds_finance_bank;AUTO_SERVER=TRUE |
| Username | sa |
| Password | sa |

Test the datasource connection.

The credentials above are intended for the local development database only.

### 3.4. Application Users

Create local WildFly application users for testing.

Execute:

```bash
/c/tools/wildfly-28.0.1.Final/bin/add-user.bat
```

Select `Application User`.

Assign the appropriate application group according to the project configuration:

- `employee`
- `customer`

For the current demonstration, a local application user named `customer` can be used.

Choose a local development password.

WildFly application users are independent of the external Trading Service credentials.

**Note:** Full authentication and role-based access control are not yet implemented. Successful access to the current SOAP endpoints does not prove that the provided credentials have been validated.

---

## 4. Trading Service Credentials

The external Trading Service requires HTTP Basic Authentication.

Credentials must not be stored in Java source files or committed to the Git repository.

### 4.1. Create the Environment File

Create a local `.env` file in the project root using the provided template:

```bash
cp -n .env.example .env
```

Open `.env` and enter the Trading Service credentials provided to the project team.

```bash
TRADING_USERNAME='YOUR_USERNAME'
TRADING_PASSWORD='YOUR_PASSWORD'
```

### 4.2. Git Protection

The `.gitignore` file contains the following rules:

```gitignore
# Trading Service credentials
.env
.env.*
!.env.example
```

Verify that `.env` is ignored:

```bash
git check-ignore -v .env
```

Verify that `.env` is not tracked by Git:

```bash
git ls-files -- .env
```

The second command must return no output.

Never commit the actual `.env` file.

Do not include actual credentials in screenshots, documentation or log output.

---

## 5. Start WildFly with Environment Variables

Stop WildFly if it is already running.

Open Git Bash in the project root.

Load the environment variables:

```bash
set -a
source .env
set +a
```

Verify that the credentials have been loaded without displaying their values:

```bash
[[ -n "$TRADING_USERNAME" && -n "$TRADING_PASSWORD" ]] && echo "Credentials loaded" || echo "Credentials missing"
```

Expected output:

```text
Credentials loaded
```

### 5.1. Normal Mode

Start WildFly in the same terminal:

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

### 5.2. Debug Mode

Alternatively, start WildFly in debug mode:

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat --debug 8787
```

Expected debug output:

```text
Listening for transport dt_socket at address: 8787
```

Wait until WildFly has started successfully.

Keep the terminal running.

**Important:** WildFly must be started from the terminal in which the environment variables were loaded. Otherwise, the Trading Service credentials may not be available to the application.

---

## 6. Maven Build

### 6.1. Initial Server Build

The client module uses Apache CXF to generate SOAP client classes from WSDL contracts.

The currently stored WSDL files import additional service definitions from the running WildFly server.

Therefore, the BankServer must be built and deployed before building the complete project, especially after changes to SOAP interfaces, DTOs or Java packages.

In IntelliJ IDEA, navigate to:

Maven → Execute Maven Goal

Execute:

```text
-pl ds-finance-bank-ear -am clean install
```

Alternatively, if Maven is available in your terminal:

```bash
mvn -pl ds-finance-bank-ear -am clean install
```

Expected result:

```text
ds-finance-bank          SUCCESS
ds-finance-bank-common   SUCCESS
ds-finance-bank-ejb      SUCCESS
ds-finance-bank-web      SUCCESS
ds-finance-bank-ear      SUCCESS

BUILD SUCCESS
```

The client module is intentionally excluded from this build.

Continue with Section 7 to deploy the generated EAR.

### 6.2. Complete Project Build

After deploying the BankServer and verifying the SOAP endpoints, build the complete project.

In IntelliJ IDEA:

Maven → ds-finance-bank → Lifecycle → clean → install

Alternatively:

```bash
mvn clean install
```

Expected result:

```text
ds-finance-bank          SUCCESS
ds-finance-bank-common   SUCCESS
ds-finance-bank-ejb      SUCCESS
ds-finance-bank-web      SUCCESS
ds-finance-bank-ear      SUCCESS
ds-finance-bank-client   SUCCESS

BUILD SUCCESS
```

Apache CXF generates the SOAP client classes during the Maven build.

Generated Java classes are located in:

```text
ds-finance-bank-client/target/generated-sources/cxf/
```

Do not manually modify or commit generated source files inside `target/`.

---

## 7. Deploy the Application

Open a second Git Bash terminal in the project root.

Copy the generated EAR file into the WildFly deployment directory:

```bash
cp ds-finance-bank-ear/target/ds-finance-bank-ear-2.0-SNAPSHOT.ear /c/tools/wildfly-28.0.1.Final/standalone/deployments/
```

Check the WildFly console.

Expected output for the initial deployment:

```text
WFLYSRV0010: Deployed
```

Expected output when replacing an existing deployment:

```text
WFLYSRV0016: Replaced deployment
```

The application is now deployed and running inside WildFly.

If the deployment fails, check the WildFly console for the actual error before continuing.

---

## 8. Verify the SOAP Services

The BankServer currently provides two SOAP services.

### 8.1. Depot Service

Open the following URL in your browser:

[http://localhost:8080/ds-finance-bank/ws/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl](http://localhost:8080/ds-finance-bank/ws/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl)

Available operations:

- `getDepotStatus()`
- `getDepotStatusById(long customerId)`

The current implementation of `getDepotStatus()` returns demonstration data.

`getDepotStatusById()` is not yet implemented.

### 8.2. Stock Service

Open the following URL:

[http://localhost:8080/ds-finance-bank/ws/StockServiceBeanImpl/StockServiceBeanImpl?wsdl](http://localhost:8080/ds-finance-bank/ws/StockServiceBeanImpl/StockServiceBeanImpl?wsdl)

Available operation:

- `searchStocks(String companyName)`

The Stock Service forwards search requests to the external Trading Service through `StockExchangeManager`.

### 8.3. WSDL Files

The client WSDL files are located in:

```text
ds-finance-bank-client/
└── src/main/resources/META-INF/wsdl-consumed/
    ├── DepotService.wsdl
    └── StockService.wsdl
```

These files are required for SOAP client generation.

The existing WSDL files can be used directly if the deployed SOAP contracts have not changed.

### 8.4. Update WSDL Files After Contract Changes

If SOAP interfaces, namespaces or DTO contracts change, first build and deploy the updated BankServer.

If the stored WSDL definitions need to be updated, download the current versions from WildFly.

Depot Service:

```bash
curl -fsS "http://localhost:8080/ds-finance-bank/ws/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl" -o ds-finance-bank-client/src/main/resources/META-INF/wsdl-consumed/DepotService.wsdl
```

Stock Service:

```bash
curl -fsS "http://localhost:8080/ds-finance-bank/ws/StockServiceBeanImpl/StockServiceBeanImpl?wsdl" -o ds-finance-bank-client/src/main/resources/META-INF/wsdl-consumed/StockService.wsdl
```

Review the downloaded files before committing them.

After updating the WSDL contracts, execute:

```bash
mvn clean install
```

Alternatively, use Maven → Lifecycle → clean → install in IntelliJ IDEA.

Apache CXF regenerates the SOAP client classes automatically.

**Important:** Generated SOAP client classes may use different Java packages from the server-side DTOs.

For example:

```text
Server DTO:
common.dto.StockDTO

Generated SOAP DTO:
common.service.StockDTO
```

The Swing client must use the generated DTO types expected by the SOAP proxy.

The server-side DTOs must remain in their corresponding common packages.

---

## 9. Start the Bank Client

Open the following class in the client module:

```text
net.froihofer.dsfinance.bank.client.BankClient
```

Run the `main()` method using IntelliJ IDEA.

The Java Swing application starts and displays the login window.

### 9.1. Login

Enter the credentials of your local WildFly application user.

For example:

```text
Login: customer
Password: your local application user password
```

Click **Sign In**.

The Customer view opens.

### 9.2. Customer View

The Customer view contains:

- Stock Search
- Available Stocks
- Buy Stock
- Sell Stock
- History
- Portfolio Holdings
- Total Portfolio Value

The current demonstration implementation displays the Customer ID and total portfolio value returned by the BankServer.

Expected demonstration values:

```text
Customer ID: 1
Total Portfolio Value: 1
```

The stock search retrieves data from the external Trading Service.

Other customer operations are not yet connected to the backend.

### 9.3. Employee View

Click **Employee** in the navigation panel.

The Employee view contains:

- Create Customer
- Search Customer
- Stock Search
- Available Stocks
- Buy for Customer
- Sell for Customer
- Customer Portfolio
- Total Portfolio Value
- Bank Volume

The Employee view is currently a graphical prototype. Its business operations are not yet connected to the backend.

### 9.4. Navigation

The navigation panel contains:

```text
Customer | Employee | Logout
```

The application uses `CardLayout` to switch between views.

Click **Logout** to return to the login window.

Role-based navigation restrictions and secure session termination are not yet implemented.

---

## 10. Trading Service Configuration

The REST configuration file is located at:

```text
ds-finance-bank-ejb/src/main/resources/trading.properties
```

Default configuration:

```properties
trading.base-url=https://edu.dedisys.org/ds-finance/ws/rs
trading.connect-timeout=5
trading.read-timeout=15
```

Timeout values are specified in seconds.

Authentication credentials are loaded separately from the environment variables.

### 10.1. Trading Package Structure

```text
trading/
├── config/
│   └── TradingConfig.java
├── dto/
│   └── TradingStockDTO.java
├── exception/
│   ├── TradingServiceException.java
│   ├── TradingHttpException.java
│   ├── TradingConnectionException.java
│   ├── TradingTimeoutException.java
│   ├── TradingMappingException.java
│   └── TradingConfigurationException.java
├── mapper/
│   └── TradingResponseMapper.java
├── security/
│   └── TradingAuthenticationFilter.java
└── StockExchangeManager.java
```

### 10.2. Implemented REST Operations

The `StockExchangeManager` provides the following operations:

| Method | HTTP Method | Purpose |
|---|---|---|
| `search()` | GET | Search for stocks |
| `quote()` | GET | Retrieve current stock prices |
| `history()` | GET | Retrieve historical stock prices |
| `buy()` | POST | Buy stocks |
| `sell()` | POST | Sell stocks |

The REST client uses:

- HTTP Basic Authentication
- External configuration
- Connection and read timeouts
- JSON deserialization
- Exception handling
- `BigDecimal` for stock prices and trade results

The search operation has been successfully tested through the complete Swing, SOAP and REST communication chain.

The remaining REST operations still require Java integration tests.

### 10.3. Financial Data Types

The existing monetary values use `BigDecimal`:

| Field | Data Type |
|---|---|
| `StockDTO.price` | BigDecimal |
| `TradingStockDTO.lastTradePrice` | BigDecimal |
| `DepotStatusDTO.totalInvested` | BigDecimal |
| `DepotStatusDTO.totalCurrent` | BigDecimal |
| Buy/Sell return values | BigDecimal |
| Market capitalization | long |
| Customer ID | long |
| Last trade timestamp | long |
| Stock quantity | int |

Market capitalization remains a `long` because the current Trading Service API returns an integer value.

Financial prices are transferred between REST, SOAP and Swing without intermediate conversion to `double`.

---

## 11. Manual REST Smoke Test

The Trading Service connection can also be verified directly inside WildFly using the IntelliJ debugger.

This test is optional because the stock search can now be executed directly from the Swing client.

### 11.1. Configure the Remote Debugger

Start WildFly in debug mode as described in Section 5.2.

In IntelliJ IDEA, navigate to:

Run → Edit Configurations → Add New Configuration → Remote JVM Debug

Configure the following parameters:

| Parameter | Value |
|---|---|
| Name | WildFly Debug |
| Debugger mode | Attach to remote JVM |
| Host | localhost |
| Port | 8787 |
| Module classpath | ds-finance-bank-ejb |

Start the debug configuration.

Expected output:

```text
Connected to the target VM,
address: 'localhost:8787',
transport: 'socket'
```

### 11.2. Set a Breakpoint

Open `DepotServiceBeanImpl.java`.

Set a breakpoint inside the `getDepotStatus()` method.

Configure the breakpoint to suspend the current thread:

```text
Suspend: Thread
```

### 11.3. Execute BankClient

Select the BankClient run configuration and start it.

Enter the local application user credentials and click **Sign In**.

Execution should stop at the breakpoint inside WildFly.

### 11.4. Execute the REST Search

Press `Alt + F8` to open Evaluate Expression.

Enter the following Java expression:

```text
((net.froihofer.dsfinance.bank.trading.StockExchangeManager)
    new javax.naming.InitialContext()
        .lookup("java:module/StockExchangeManager"))
        .search("Apple")
```

Click Evaluate.

The current manual test requires permission to invoke the EJB method.

During local development, `search()` was temporarily annotated with `@PermitAll`.

This temporary permission must not replace the final project security configuration.

### 11.5. Verify the Result

The expected result is a list of `TradingStockDTO` objects.

Example from the successful manual test:

```text
ArrayList
size = 6
```

Expand an individual object to inspect its fields:

- `symbol`
- `companyName`
- `stockExchange`
- `lastTradePrice`
- `lastTradeTime`
- `marketCapitalization`

The number of results and prices may change depending on the external Trading Service data.

Resume execution using `F9` after completing the test.

---

## 12. Quick Start – Complete Startup Procedure

This section provides the complete startup sequence for the integrated version of the project.

Before starting, ensure that:

- The correct project branch is checked out.
- WildFly is installed.
- The H2 datasource has been configured.
- Local application users have been created.
- The `.env` file contains the Trading Service credentials.

The following procedure was tested with the `integration` branch.

### Step 1 – Load Environment Variables

Open Git Bash in the project root:

```bash
set -a
source .env
set +a
```

### Step 2 – Start WildFly

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Keep this terminal running.

### Step 3 – Build the BankServer

In IntelliJ IDEA:

Maven → Execute Maven Goal

```text
-pl ds-finance-bank-ear -am clean install
```

Expected result:

```text
BUILD SUCCESS
```

### Step 4 – Deploy the BankServer

Open a second Git Bash terminal:

```bash
cp ds-finance-bank-ear/target/ds-finance-bank-ear-2.0-SNAPSHOT.ear /c/tools/wildfly-28.0.1.Final/standalone/deployments/
```

Wait for successful deployment.

### Step 5 – Verify SOAP Endpoints

Depot Service:

```text
http://localhost:8080/ds-finance-bank/ws/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl
```

Stock Service:

```text
http://localhost:8080/ds-finance-bank/ws/StockServiceBeanImpl/StockServiceBeanImpl?wsdl
```

Both WSDL documents must be accessible.

### Step 6 – Build the Complete Project

In IntelliJ IDEA:

Maven → ds-finance-bank → Lifecycle → clean → install

Expected result:

```text
BUILD SUCCESS
```

### Step 7 – Start the Swing Client

Run:

```text
net.froihofer.dsfinance.bank.client.BankClient
```

The login window should appear.

### Step 8 – Test SOAP Communication

Enter the local application user credentials.

Click **Sign In**.

Verify the values displayed in the Customer view:

```text
Customer ID: 1
Total Portfolio Value: 1
```

These demonstration values are returned by the BankServer through SOAP.

### Step 9 – Test SOAP and REST Integration

In the Customer view:

1. Enter `Apple` in the Company Name field.
2. Click **Search**.
3. Wait for the response.
4. Verify the Available Stocks table.

Example from the successful integration test:

| Company | Symbol |
|---|---|
| Apple Inc | AAPL |
| ETF Opportunities Trust | AAPX |
| NEOS ETF Trust | AAPY |
| Apple Hospitality REIT Inc | APLE |
| Pineapple Financial Inc | PAPL |
| Pineapple Energy Inc | PEGY |

The table also displays the stock price and market capitalization returned by the Trading Service.

The displayed values and number of results may change.

The complete communication chain is:

```text
CustomerPanel
        |
        v
StockSoapClient
        |
        | SOAP / HTTP
        v
StockServiceBeanImpl
        |
        | EJB
        v
StockExchangeManager
        |
        | REST / HTTPS
        v
External Trading Service
```

The response follows the same chain in the opposite direction.

```text
TradingStockDTO
        |
        v
StockDTO
        |
        | SOAP Response
        v
Generated SOAP DTO
        |
        v
Swing JTable
```

SOAP requests are executed asynchronously using `SwingWorker`, allowing the graphical interface to remain responsive during network communication.

### Step 10 – Test Navigation

Verify the following navigation sequence:

```text
Login
  |
  v
Customer
  |
  v
Employee
  |
  v
Customer
  |
  v
Logout
  |
  v
Login
```

---

## 13. Troubleshooting

| Problem | Possible Cause | Solution |
|---|---|---|
| Client build fails during `wsdl2java` | WildFly is not running or the SOAP endpoints are unavailable | Start WildFly and deploy the EAR |
| WSDL namespace mismatch | SOAP packages or contracts have changed | Download the updated WSDL and regenerate the client |
| Incompatible DTO types | Server-side DTO imported instead of generated SOAP DTO | Check client imports |
| Trading Service HTTP 401 | Missing or incorrect external credentials | Verify `.env` and restart WildFly with loaded environment variables |
| Connection timeout | External Trading Service unavailable or network problem | Check network connectivity and timeout configuration |
| SOAP request failed | WildFly unavailable or SOAP communication error | Check deployment and server logs |
| Stock search failed | SOAP, REST or Trading Service error | Check WildFly and client logs |
| EAR deployment failed | Datasource or application configuration problem | Check WildFly logs and datasource settings |

Do not modify generated source files to resolve SOAP compatibility problems.

Update the source contracts or WSDL configuration and regenerate the client through Maven.

---

## 14. Current Implementation Status

### 14.1. Implemented and Tested

- Maven project build
- WildFly EAR deployment
- Java Swing frontend startup
- Login, Customer and Employee views
- Customer and Employee view switching
- Logout navigation
- SOAP communication between Swing and BankServer
- REST communication between BankServer and Trading Service
- End-to-end stock search
- Stock search result visualization in JTable
- BigDecimal migration for existing monetary fields
- Transmission of decimal stock prices through REST and SOAP
- Environment-based Trading Service credentials
- Separation of DTOs and service interfaces
- Asynchronous SOAP requests using SwingWorker

### 14.2. Implemented but Not Fully Tested

- REST stock quote
- REST stock history
- REST buy and sell operations
- Extended exception handling
- Connection and read timeout handling

### 14.3. Remaining Tasks

- Server-side authentication
- Role-based access control
- Secure session management
- Customer creation and search
- Buy and Sell integration in the frontend
- Stock history visualization
- Portfolio management
- Bank volume calculation
- JPA entities and database-backed business operations
- Database persistence tests
- Automated unit and integration tests
- Complete end-to-end testing

### 14.4. Security Limitations

The current implementation is intended for local development and integration testing.

Some EJB and SOAP service methods use temporary `@PermitAll` permissions.

The current login flow does not provide complete authentication or authorization.

Customer and Employee views can currently be switched without role validation.

These limitations must be addressed before the final release.

---

## 15. Shutdown

Close the Swing client.

Stop WildFly in its Git Bash terminal by pressing:

```text
Ctrl + C
```

Wait until the server has shut down.

---

## 16. Development Rules

- Never commit actual Trading Service credentials.
- Never commit the `.env` file.
- Never commit temporary login or password values.
- Never commit Maven `target/` directories.
- Never manually modify generated SOAP client classes.
- Use `BigDecimal` for financial prices and monetary calculations.
- Keep SOAP communication separate from GUI logic.
- Keep external REST communication on the BankServer.
- Rebuild and deploy the BankServer before regenerating SOAP clients after contract changes.
- Verify the Maven build and affected communication paths before committing changes.
- Replace temporary testing permissions with proper access control before the final release.

---

**Last verified integration test:** 09 December 2026

**Branch:** `integration`

**Result:** Successful end-to-end stock search through Java Swing → SOAP → BankServer → REST → Trading Service.