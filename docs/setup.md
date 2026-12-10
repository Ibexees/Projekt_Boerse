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

### Create Management and Application Users

Run:

```bash
/c/tools/wildfly-28.0.1.Final/bin/add-user.bat
```

Create:

- **Management User** for WildFly administration.
- **Application Users** with the appropriate groups (`customer`, `employee`).

### Configure H2 Datasource

Start WildFly:

```bash
/c/tools/wildfly-28.0.1.Final/bin/standalone.bat
```

Open [http://localhost:9990](http://localhost:9990).

Navigate to Configuration → Subsystems → Datasources & Drivers → Datasources.

Create the following datasource:

| Parameter | Value |
|---|---|
| Name | DsFinanceBankDS |
| JNDI Name | java:/datasources/DsFinanceBankDS |
| Driver | h2 |
| Connection URL | jdbc:h2:~/ds_finance_bank;AUTO_SERVER=TRUE |
| Username | sa |
| Password | sa |

Test the connection and stop WildFly using `Ctrl+C`.

## 3. Trading Service Credentials

Create `.env` in the project root:

```bash
cp -n .env.example .env
```

Enter the credentials provided to the project team:

```dotenv
TRADING_USERNAME='YOUR_USERNAME'
TRADING_PASSWORD='YOUR_PASSWORD'
```

Never commit `.env` or actual credentials.

## 4. Automated Build and Deployment

Open Git Bash in the project root and execute:

```bash
powershell.exe -NoProfile -File scripts/build.ps1
```

Enter your WildFly installation directory when prompted.

The script automatically:

1. Loads environment variables.
2. Checks and starts WildFly.
3. Builds the server modules.
4. Deploys the EAR and waits for deployment completion.
5. Checks WSDL availability.
6. Generates SOAP classes and builds the client.
7. Verifies the build artifacts.

**Execution order matters:** the server must be deployed before building the client because Apache CXF requires the live WSDL contracts.

Expected result:

```text
=== BUILD SUCCESSFUL ===
You can now start the Swing client manually.
```

Run the same script again after code changes.

## 5. Start the Client

Run the following class in IntelliJ IDEA:

```text
net.froihofer.dsfinance.bank.client.BankClient
```

Enter your local application user credentials.

Verify Depot loading and Stock Search.

## 6. Troubleshooting

| Problem | Solution |
|---|---|
| Java or Maven error | Check JDK 17 and JAVA_HOME |
| Deployment failed | Check WildFly logs and datasource |
| WSDL unavailable | Check server deployment |
| Trading Service HTTP 401 | Verify `.env` and restart WildFly |
| SOAP generation failed | Check WSDL contracts and rebuild |

If `.env` changes, restart WildFly before rebuilding. An already running server cannot receive updated environment variables.

Do not manually modify generated classes in `target/`.

## 7. Shutdown

Close the Swing client and stop WildFly using `Ctrl+C` in its console.

---

**Tested:** Windows 10, JDK 17, WildFly 28.0.1.Final.

**Last verified:** 10 December 2026.

**Branch:** `integration`.