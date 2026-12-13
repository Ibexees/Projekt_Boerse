<#
    DS Finance Bank - Automated Build & Deployment

    Execution steps:

    1. Load environment variables
       Provide credentials for Trading Service authentication
       and employee initialization.

    2. Check, start and configure WildFly
       Start WildFly if necessary.
       Wait until the server is fully initialized.
       Configure Elytron for database-backed authentication.

    3. Build server modules
       Compile Common, EJB, Web and EAR in dependency order.

    4. Deploy EAR
       Replace the existing application and wait for deployment completion.

    5. Check WSDL availability
       Ensure the required SOAP service contracts are accessible.

    6. Build client
       Generate SOAP classes using Apache CXF, compile and package the client.

    7. Verify build artifacts
       Ensure the server EAR and client JAR have been created.

    IMPORTANT: Execution order matters.
    The server must be successfully deployed before building
    the client because some WSDL imports require a running server.

    The script stops if any step fails.
    The Swing client must be started manually.
#>

param(
    [string]$WildFlyHome = $env:WILDFLY_HOME
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$wrapper = Join-Path $root 'mvnw.cmd'
$earName = 'ds-finance-bank-ear-2.0-SNAPSHOT.ear'
$ear = Join-Path $root "ds-finance-bank-ear\target\$earName"
$clientJar = Join-Path $root 'ds-finance-bank-client\target\ds-finance-bank-client-2.0-SNAPSHOT.jar'
$step = 'Initialization'

# Load shared helper functions
. (Join-Path $PSScriptRoot 'common.ps1')



Write-Host "`n=== DS Finance Bank - Build & Deployment ===" -ForegroundColor Cyan

Push-Location -LiteralPath $root
$exitCode = 0

try {

    # Step 1: Load environment variables.
    . (Join-Path $PSScriptRoot 'load-env.ps1')

    # Step 2: Check and start WildFly.
    . (Join-Path $PSScriptRoot 'setup-wildfly.ps1')

    # Step 3: Build server modules.
    $step = 'Server build'

    Write-Step '3' 'Building server modules...' 'Maven resolves the reactor order: Common -> EJB -> Web -> EAR.'

    Invoke-Maven @('-pl', 'ds-finance-bank-ear', '-am', 'clean', 'install')

    if (-not (Test-Path -LiteralPath $ear -PathType Leaf)) {
        throw 'EAR artifact not found after build.'
    }

    # Step 4: Deploy the new EAR.
    . (Join-Path $PSScriptRoot 'deploy-ear.ps1')

    # Configure client TLS truststore.
    . (Join-Path $PSScriptRoot 'setup-tls.ps1')

    # Step 5: Check WSDL availability.
    . (Join-Path $PSScriptRoot 'check-wsdl.ps1')

    # Step 6: Build client.

    $step = 'Client build'

    Write-Step '6' 'Building client...' 'Generate SOAP classes with Apache CXF, compile Java and package the client.'

    Invoke-Maven @('-pl', 'ds-finance-bank-client', 'clean', 'install')

    Write-Ok 'Client build successful.'


    # Step 7: Verify generated artifacts.

    $step = 'Artifact verification'

    Write-Step '7' 'Verifying build artifacts...' 'Check that the server EAR and client JAR are available.'

    foreach ($artifact in @($ear, $target, $clientJar)) {
        if (-not (Test-Path -LiteralPath $artifact -PathType Leaf)) {
            throw "Artifact missing: $artifact"
        }
    }

    Write-Ok 'All required build artifacts are available.'

    Write-Host "`n=== BUILD SUCCESSFUL ===" -ForegroundColor Green
    Write-Host 'Start the Swing client using scripts/start-client.ps1.'

} catch {
    $exitCode = 1

    Write-Host "`n[ERROR] $step : $($_.Exception.Message)" -ForegroundColor Red
    Write-Host '=== BUILD FAILED ===' -ForegroundColor Red

} finally {
    Pop-Location
}

exit $exitCode
