# DS Finance Bank – Setup Guide

## 1. Prerequisites

- Windows 10/11
- Java JDK 17
- WildFly 28.0.1.Final
- Git Bash
- IntelliJ IDEA (optional)

Maven Wrapper is included in the repository. No separate Maven installation is required.

## 2. WildFly Configuration

Extract WildFly to a local directory, for example:

```text
C:\tools\wildfly-28.0.1.Final
```

### Create a Management User

Run:

```bash
/c/tools/wildfly-28.0.1.Final/bin/add-user.bat
```

Create a **Management User** for WildFly administration and access to the management console.

The new CustomerService uses database-backed authentication. Its bank users do not need to be created with `add-user.bat`. Existing Application Users may still be needed by legacy functionality until client and service migration is complete.

### Configure H2 Datasource

Start WildFly:

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Open [http://localhost:9990](http://localhost:9990).

Navigate to Configuration → Subsystems → Datasources & Drivers → Datasources.

Create the following datasource if it does not already exist:

| Parameter | Value |
|---|---|
| Name | DsFinanceBankDS |
| JNDI Name | java:/datasources/DsFinanceBankDS |
| Driver | h2 |
| Connection URL | `jdbc:h2:~/ds_finance_bank;AUTO_SERVER=TRUE` |
| Username | sa |
| Password | sa |

Test the connection and stop WildFly using `Ctrl+C`.

Datasource configuration remains a manual prerequisite. The H2 credentials above are intended for local development only.

## 3. Environment Variables

Create `.env` in the project root:

```bash
cp -n .env.example .env
```

Enter the Trading Service credentials provided to the project team and choose a local employee password:

```dotenv
TRADING_USERNAME='YOUR_USERNAME'
TRADING_PASSWORD='YOUR_PASSWORD'
BANK_EMPLOYEE_USERNAME='admin'
BANK_EMPLOYEE_PASSWORD='YOUR_LOCAL_EMPLOYEE_PASSWORD'
```

All four variables must be set. Never commit `.env` or actual credentials.

The initial employee credentials are separate from the WildFly management credentials. At application startup, `EmployeeBootstrap` creates the employee and assigns the `EMPLOYEE` role if the configured username does not already exist. Passwords are stored as BCrypt hashes (cost factor 12).

Existing accounts are preserved. Changing `BANK_EMPLOYEE_PASSWORD` in `.env` does not reset the password of an existing account.

## 4. Automated Build and Deployment

Open Git Bash in the project root and execute:

```bash
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/build.ps1
```

Enter your WildFly installation directory when prompted.

The script automatically:

1. Loads Trading Service and initial employee credentials.
2. Checks and starts WildFly, then runs `scripts/configure-elytron.cli`.
3. Builds the server modules.
4. Deploys the EAR and waits for deployment completion.
5. Checks the DepotService and StockService WSDL contracts.
6. Generates SOAP classes and builds the client.
7. Verifies the build artifacts.

The Elytron CLI script creates the JDBC realm `BankRealm`, the security domain `BankDomain` and the corresponding EJB3 and Undertow mappings if they do not already exist. Existing resources are not overwritten.

During deployment, JPA initializes or updates the database schema. `BankBootstrap` initializes the bank if necessary, and `EmployeeBootstrap` initializes the configured employee if necessary. Existing records are preserved.

**Execution order matters:** the server must be deployed before building the client because Apache CXF requires the live WSDL contracts.

Expected result:

```text
=== BUILD SUCCESSFUL ===
You can now start the Swing client manually.
```

Run the same script again after code changes. If `.env` changes, stop WildFly before rebuilding so the new server process inherits the updated environment variables.

## 5. Verify the CustomerService Backend

The CustomerService uses HTTPS and HTTP Basic Authentication. Only users with the `EMPLOYEE` role may call `createCustomer`. Newly created customers receive the `CUSTOMER` role.

SOAP endpoint:

```text
https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl
```

Check WSDL availability:

```bash
curl -k -s -o /dev/null -w "%{http_code}\n" "https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl?wsdl"
```

Expected result: `200`.

Check authentication with the configured employee username (replace `admin` if necessary):

```bash
curl -k -i -u admin -X POST "https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl"
```

Enter the employee password when prompted. A successful authentication with this intentionally empty SOAP request produces a SOAP Fault containing `Unexpected EOF in prolog` (HTTP 500). Invalid credentials produce HTTP 401.

The `-k` option is for local diagnostics with WildFly's development certificate only. Do not disable certificate verification in the application or send credentials over plain HTTP. Use a trusted certificate or an appropriately configured client truststore for normal HTTPS connections.

## 6. Start the Client

Run the following class in IntelliJ IDEA:

```text
net.froihofer.dsfinance.bank.client.BankClient
```

The existing Swing client can be built. Integration of Create Customer and the new database-backed login into the Swing client is still pending. Runtime compatibility of legacy Depot and Stock functionality with the new security configuration has not yet been verified.

## 7. Troubleshooting

| Problem | Solution |
|---|---|
| Java or Maven error | Check JDK 17 and JAVA_HOME |
| Elytron configuration failed | Check WildFly management connectivity and the datasource configuration |
| Deployment failed | Check WildFly logs and datasource |
| WSDL unavailable | Check server deployment and the correct HTTP/HTTPS endpoint |
| Trading Service HTTP 401 | Verify `.env` and restart WildFly |
| CustomerService HTTP 401 | Verify the employee credentials and BankDomain configuration |
| Employee account not initialized | Check `.env`, restart WildFly and inspect the server log |
| HTTPS certificate error | Configure certificate trust; use `curl -k` only for local diagnostics |
| SOAP generation failed | Check WSDL contracts and rebuild |

An already running server cannot receive updated environment variables from the build script. Do not manually modify generated classes in `target/`.

## 8. Shutdown

Close the Swing client and stop WildFly using `Ctrl+C` in its console, or run:

```bash
/c/tools/wildfly-28.0.1.Final/bin/jboss-cli.bat --connect --command=":shutdown"
```

---

**Tested:** Windows 10, JDK 17, WildFly 28.0.1.Final.

**Last verified:** 12 December 2026.

**Branch:** `integration`.

**Verification status:** Build and deployment, automated Elytron invocation on an existing configured WildFly installation, and manual CustomerService backend tests (authentication, role authorization, customer creation, validation, rollback and bootstrap restart) passed. A complete setup on a fresh WildFly installation and Swing client integration are still pending.
