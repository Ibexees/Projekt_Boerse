# DS Finance Bank – Setup Guide

## 1. Prerequisites

- Windows 10/11
- Java JDK 17
- WildFly 28.0.1.Final
- Git Bash
- PowerShell 5.1 or later
- IntelliJ IDEA (optional)

Java and keytool must be available in PATH.

Maven Wrapper is included in the repository.
No separate Maven installation is required.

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

Create a **Management User** for WildFly administration
and access to the management console.

CustomerService uses database-backed authentication.
Bank users do not need to be created with `add-user.bat`.

Existing Application Users may still be required by legacy
functionality until the migration is complete.

### Configure H2 Datasource

Start WildFly:

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Open http://localhost:9990.

Navigate to:

Configuration → Subsystems → Datasources & Drivers → Datasources.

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

Datasource configuration remains a manual prerequisite.
The H2 credentials are intended for local development only.

## 3. Environment Variables

Create `.env` in the project root:

```bash
cp -n .env.example .env
```

Enter the Trading Service credentials and choose
a local employee password:

```dotenv
TRADING_USERNAME='YOUR_USERNAME'
TRADING_PASSWORD='YOUR_PASSWORD'
BANK_EMPLOYEE_USERNAME='admin'
BANK_EMPLOYEE_PASSWORD='YOUR_LOCAL_EMPLOYEE_PASSWORD'
```

All four variables must be set.

Never commit `.env` or actual credentials.

The initial employee credentials are separate from
the WildFly management credentials.

At application startup, `EmployeeBootstrap` creates
the employee and assigns the `EMPLOYEE` role if the
configured username does not already exist.

Passwords are stored as BCrypt hashes (cost factor 12).

Existing accounts are preserved. Changing
`BANK_EMPLOYEE_PASSWORD` does not reset the password
of an existing account.

## 4. Automation Scripts

The build and deployment process is divided into
responsibility-specific PowerShell scripts.

```text
scripts/
├── build.ps1
├── common.ps1
├── load-env.ps1
├── setup-wildfly.ps1
├── configure-elytron.cli
├── deploy-ear.ps1
├── setup-tls.ps1
├── check-wsdl.ps1
└── start-client.ps1
```

| Script | Responsibility |
|---|---|
| build.ps1 | Main build and deployment orchestration |
| common.ps1 | Shared helper functions |
| load-env.ps1 | Environment variable configuration |
| setup-wildfly.ps1 | WildFly startup, readiness and Elytron configuration |
| configure-elytron.cli | Database-backed authentication configuration |
| deploy-ear.ps1 | EAR deployment and verification |
| setup-tls.ps1 | Client TLS truststore configuration |
| check-wsdl.ps1 | SOAP contract availability checks |
| start-client.ps1 | Swing client startup with TLS configuration |

Only `build.ps1` and `start-client.ps1` need to be
executed directly during normal development.

## 5. Automated Build and Deployment

Open Git Bash in the project root and execute:

```bash
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/build.ps1
```

Enter your WildFly installation directory when prompted.

The script automatically:

1. Loads Trading Service and initial employee credentials.
2. Starts WildFly if necessary, waits for server readiness
   and configures Elytron.
3. Builds the server modules.
4. Deploys the EAR, verifies deployment completion
   and configures the client TLS truststore.
5. Checks the DepotService and StockService WSDL contracts.
6. Generates SOAP classes and builds the client.
7. Verifies the build artifacts.

The Elytron CLI script creates the JDBC realm `BankRealm`,
the security domain `BankDomain` and the corresponding
EJB3 and Undertow mappings if they do not already exist.

Existing Elytron resources are not overwritten.

During deployment, JPA initializes or updates the
database schema.

`BankBootstrap` initializes the bank if necessary.
`EmployeeBootstrap` initializes the configured employee
if necessary.

Existing database records are preserved.

**Execution order matters:** the server must be deployed
before building the client because the existing Depot
and Stock WSDL imports require a running server.

The CustomerService WSDL contract is stored locally
in the client resources.

Expected result:

```text
=== BUILD SUCCESSFUL ===
Start the Swing client using scripts/start-client.ps1.
```

Run the same script again after code changes.

If `.env` changes, stop WildFly before rebuilding so
the new server process inherits the updated variables.

## 6. Automated TLS Configuration

CustomerService uses HTTPS on port 8443.

The `setup-tls.ps1` script automatically:

1. Locates the WildFly application keystore.
2. Exports the public server certificate.
3. Creates a dedicated PKCS12 client truststore.
4. Imports the server certificate into the truststore.

The generated files are stored outside the Git repository:

```text
~/.ds-finance-bank/
├── server.crt
└── truststore.p12
```

The TLS automation assumes the default local WildFly
application keystore, alias and password.

The server's private key is not exported.
The server keystore and global Java `cacerts` truststore
are not modified.

Certificate verification remains enabled.

This configuration is intended for local development.
Production environments must use appropriately managed
certificates and truststores.

## 7. Start the Client

After a successful build, execute:

```bash
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/start-client.ps1
```

The script automatically starts the Swing client
with its dependencies and TLS truststore configuration.

IntelliJ IDEA is not required.

### Create Customer

1. Enter the configured employee credentials.
2. Open the Employee view.
3. Complete the Create Customer form.
4. Click Create Customer.

Expected result:

```text
Customer created. ID: ...
```

The customer is persisted in the database with:

- Personal information
- Address
- BCrypt password hash
- CUSTOMER role
- Individual depot

The form is cleared after successful customer creation.

Duplicate usernames, invalid credentials and insufficient
permissions are rejected by the backend.

## 8. Verify the CustomerService Backend

CustomerService uses HTTPS and HTTP Basic Authentication.

Only users with the `EMPLOYEE` role may call
`createCustomer`.

SOAP endpoint:

```text
https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl
```

Check WSDL availability:

```bash
curl --cacert "$HOME/.ds-finance-bank/server.crt" \
  -s -o /dev/null -w "%{http_code}\n" \
  "https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl?wsdl"
```

Expected result: `200`.

Check employee authentication:

```bash
curl --cacert "$HOME/.ds-finance-bank/server.crt" \
  -i -u admin -X POST \
  "https://localhost:8443/ds-finance-bank/ws/CustomerServiceBeanImpl/CustomerServiceBeanImpl"
```

Enter the employee password when prompted.

An authenticated but intentionally empty SOAP request
produces a SOAP Fault containing `Unexpected EOF in prolog`
(HTTP 500).

Invalid credentials produce HTTP 401.

Do not disable certificate verification in the application.

## 9. Database Verification

Start the H2 Shell:

```bash
java -cp "C:/tools/wildfly-28.0.1.Final/modules/system/layers/base/com/h2database/h2/main/h2-2.1.214.jar" org.h2.tools.Shell
```

Adjust the WildFly path if necessary.

Connection settings:

```text
URL: jdbc:h2:~/ds_finance_bank;AUTO_SERVER=TRUE;IFEXISTS=TRUE
User: sa
Password: sa
```

### Verify Customers, Roles and Depots

```sql
SELECT C.CUSTOMERID, P.USERNAME, PR.ROLE, D.DEPOTID
FROM CUSTOMER C
JOIN PERSON P ON C.PERSONID = P.PERSONID
JOIN PERSONROLE PR ON P.PERSONID = PR.PERSONID
JOIN DEPOT D ON C.CUSTOMERID = D.CUSTOMERID;
```

### Verify BCrypt Password Hashing

```sql
SELECT USERNAME,
       LEFT(PASSWORDHASH, 7) AS HASH_PREFIX,
       LENGTH(PASSWORDHASH) AS HASH_LENGTH
FROM PERSON;
```

Expected hash prefix: `$2a$12$`.

Expected hash length: `60`.

## 10. Troubleshooting

| Problem | Solution |
|---|---|
| Java or Maven error | Check JDK 17, PATH and JAVA_HOME |
| Elytron configuration failed | Check WildFly and datasource configuration |
| Deployment failed | Check the WildFly server log |
| WSDL unavailable | Check server deployment and endpoint |
| Trading Service HTTP 401 | Verify `.env` and restart WildFly |
| CustomerService HTTP 401 | Verify employee credentials and BankDomain |
| Employee not initialized | Check `.env` and restart WildFly |
| Certificate export failed | Check the WildFly application keystore configuration |
| HTTPS certificate error | Rebuild the local truststore and verify hostname and certificate validity |
| Client JAR missing | Execute `build.ps1` |
| SOAP generation failed | Check WSDL contracts and rebuild |
| Customer creation failed | Check credentials, permissions, required fields and username uniqueness |

An already running WildFly server cannot receive
updated environment variables from the build script.

Do not manually modify generated classes in `target/`.

## 11. Known Limitations

- Frontend login validation is not yet implemented.
- Role-dependent frontend navigation is not yet implemented.
- Backend authentication and authorization protect
  CustomerService independently of the GUI.
- Legacy DepotService and StockService still use HTTP.
- Customer search and trading functionality are not
  covered by the Create Customer verification.
- GUI error messages are currently generic.
- A complete setup on a fresh WildFly installation
  has not yet been verified.
- Automated Java tests are not yet available.

Use this configuration for local development only.

## 12. Shutdown

Close the Swing client and stop WildFly using `Ctrl+C`
in its console, or run:

```bash
/c/tools/wildfly-28.0.1.Final/bin/jboss-cli.bat --connect --command=":shutdown"
```

---

**Tested environment:** Windows 10, JDK 17,
WildFly 28.0.1.Final.

**Last verified:** 13 December 2026.

**Branch:** `integration`.

### Verification Status

| Test | Result |
|---|---|
| Server build and deployment | Passed |
| WildFly startup and readiness | Passed |
| Elytron configuration | Passed |
| JPA persistence | Passed |
| Employee and bank initialization | Passed |
| BCrypt password hash format | Passed |
| Transaction rollback | Passed |
| HTTPS CustomerService | Passed |
| Automated TLS configuration | Passed |
| Standalone Swing client startup | Passed |
| GUI customer creation | Passed |
| Customer role and depot creation | Passed |
| Duplicate username rejection | Passed |
| Invalid credentials rejection | Passed |
| Unauthorized customer creation rejection | Passed |
| GUI form reset | Passed |