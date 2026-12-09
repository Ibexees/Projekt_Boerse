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

Open the project in IntelliJ IDEA.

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


### 3.2. Start WildFly

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Open the WildFly Administration Console:

http://localhost:9990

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



### 3.4. Application Users

Application users are required for authenticated access to the BankServer.

Execute:

```bash
/c/tools/wildfly-28.0.1.Final/bin/add-user.bat
```

Select `Application User`.

Assign the appropriate role according to the project configuration:

- `employee`
- `customer`

WildFly application users are independent of the external Trading Service credentials.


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

Never commit the actual `.env` file.


Do not include actual credentials in screenshots.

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

Keep the terminal running.


---

## 6. Maven Build

### 6.1. Standard Build

WildFly must be running, and the existing SOAP service must be deployed and accessible before building the complete project.

In IntelliJ IDEA, navigate to:

Maven → Lifecycle → clean → install

Alternatively, if Maven is available in your terminal:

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


### 6.2. Initial Build Without an Existing Deployment

The client module requires access to the deployed SOAP service for WSDL-based code generation.

If no EAR has been deployed yet, try building the EAR module and its dependencies first:

```bash
mvn -pl ds-finance-bank-ear -am clean install
```

Deploy the generated EAR as described in the next section.

After the SOAP service becomes available, execute the complete Maven build.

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

---

## 8. Verify the SOAP Service

Open the following URL in your browser:

http://localhost:8080/ds-finance-bank/ws/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl

The browser should display the WSDL document.


---

## 9. Start the Bank Client

Open `BankClient.java` in the client module.

Ensure that the client configuration matches your local WildFly installation and application user credentials.

Run the `main()` method using IntelliJ IDEA.

Expected result for the existing demonstration implementation:

```text
1

Process finished with exit code 0
```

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


---

## 11. Manual REST Smoke Test

The Trading Service connection can be verified directly inside WildFly using the IntelliJ debugger.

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

Select the BankClient run configuration and start it using Run.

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


The current manual test requires permission to invoke the EJB method. During local development, `search()` was temporarily annotated with `@PermitAll`.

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
- `stock