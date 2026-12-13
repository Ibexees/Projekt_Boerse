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

function Write-Step([string]$Number, [string]$Title, [string]$Purpose) {
    Write-Host "`n[$Number/7] $Title" -ForegroundColor Cyan
    Write-Host "      $Purpose"
}

function Write-Ok([string]$Message) {
    Write-Host "      [OK] $Message" -ForegroundColor Green
}

function Test-Port([int]$Port) {
    $tcp = New-Object System.Net.Sockets.TcpClient
    try {
        $task = $tcp.ConnectAsync('127.0.0.1', $Port)
        return ($task.Wait(500) -and $tcp.Connected)
    } catch {
        return $false
    } finally {
        $tcp.Dispose()
    }
}

function Get-MarkerTime([string]$Path) {
    if (Test-Path -LiteralPath $Path -PathType Leaf) {
        return (Get-Item -LiteralPath $Path).LastWriteTimeUtc
    }
    return $null
}

function Invoke-Maven([string[]]$MavenArgs) {
    Write-Host ("      > mvnw.cmd " + ($MavenArgs -join ' '))
    & $wrapper @MavenArgs

    if ($LASTEXITCODE -ne 0) {
        throw "Maven failed with exit code $LASTEXITCODE."
    }
}

function Wait-Wsdl([string]$Name, [string]$Url) {
    Write-Host "      GET $Url"
    $deadline = (Get-Date).AddSeconds(60)

    do {
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 5
            [xml]$document = $response.Content

            if ($response.StatusCode -eq 200 -and
                    $document.DocumentElement.LocalName -eq 'definitions' -and
                    $document.DocumentElement.NamespaceURI -eq 'http://schemas.xmlsoap.org/wsdl/') {

                Write-Ok "$Name available (HTTP 200, WSDL XML)."
                return
            }
        } catch {
            # Deployment may still be initializing.
        }

        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $deadline)

    throw "$Name WSDL is not available or is not valid WSDL XML."
}

Write-Host "`n=== DS Finance Bank - Build & Deployment ===" -ForegroundColor Cyan

Push-Location -LiteralPath $root
$exitCode = 0

try {
    # Step 1: Load environment variables.

    $step = 'Environment configuration'

    Write-Step '1' 'Loading environment variables...' 'Required for Trading Service authentication and employee initialization.'

    if (-not (Test-Path -LiteralPath $wrapper -PathType Leaf)) {
        throw 'Maven Wrapper not found. Expected mvnw.cmd in the project root.'
    }

    $envFile = Join-Path $root '.env'

    if (-not (Test-Path -LiteralPath $envFile -PathType Leaf)) {
        throw '.env not found in the project root. Configure it before building.'
    }

    $credentials = @{}

    foreach ($line in (Get-Content -LiteralPath $envFile)) {
        if ($line -match '^\s*(?:export\s+)?(TRADING_USERNAME|TRADING_PASSWORD|BANK_EMPLOYEE_USERNAME|BANK_EMPLOYEE_PASSWORD)\s*=\s*(.*?)\s*$') {
            $name = $Matches[1]
            $value = $Matches[2]

            if ($value.Length -ge 2 -and
                    (($value.StartsWith('"') -and $value.EndsWith('"')) -or
                            ($value.StartsWith("'") -and $value.EndsWith("'")))) {

                $value = $value.Substring(1, $value.Length - 2)
            }

            $credentials[$name] = $value
        }
    }

    foreach ($name in @(
        'TRADING_USERNAME',
        'TRADING_PASSWORD',
        'BANK_EMPLOYEE_USERNAME',
        'BANK_EMPLOYEE_PASSWORD'
    )) {
        if ([string]::IsNullOrWhiteSpace($credentials[$name])) {
            throw "Missing $name in .env."
        }

        [Environment]::SetEnvironmentVariable(
                $name, $credentials[$name], 'Process'
        )
    }

    Write-Ok 'Trading and employee credentials loaded without displaying their values.'


    # Step 2: Check and start WildFly.

    $step = 'WildFly startup'

    Write-Step '2' 'Checking WildFly...' 'The server must be running for deployment and SOAP services.'

    if ([string]::IsNullOrWhiteSpace($WildFlyHome)) {
        $WildFlyHome = Read-Host '      Enter WildFly installation directory (not the bin directory)'
    }

    if ([string]::IsNullOrWhiteSpace($WildFlyHome)) {
        throw 'WildFly directory is required.'
    }

    $WildFlyHome = (Resolve-Path -LiteralPath $WildFlyHome.Trim().Trim('"')).Path
    $standalone = Join-Path $WildFlyHome 'bin\standalone.bat'
    $deployDir = Join-Path $WildFlyHome 'standalone\deployments'

    if (-not (Test-Path -LiteralPath $standalone -PathType Leaf) -or
            -not (Test-Path -LiteralPath $deployDir -PathType Container)) {

        throw 'Invalid WildFly installation directory or missing deployments directory.'
    }

    Write-Host "      WildFly directory: $WildFlyHome"

    if ((Test-Port 8080) -or (Test-Port 9990)) {
        Write-Host '      [WARN] A server is already listening on a WildFly port.' -ForegroundColor Yellow
        Write-Host '      Reusing it. Make sure it belongs to the selected WildFly installation.'
        Write-Host '      Existing JVM credentials cannot be verified or changed by this script.'
    } else {
        Write-Host '      > standalone.bat --debug 8787'

        $env:JBOSS_HOME = $WildFlyHome

        Start-Process -FilePath $standalone `
            -ArgumentList '--debug', '8787' `
            -WorkingDirectory (Split-Path -Parent $standalone)
    }

    $deadline = (Get-Date).AddSeconds(120)

    while (-not ((Test-Port 8080) -and (Test-Port 9990))) {
        if ((Get-Date) -ge $deadline) {
            throw 'WildFly ports 8080 and 9990 did not become available.'
        }

        Start-Sleep -Seconds 2
    }

    Write-Ok 'WildFly HTTP and management ports are available.'

    # Configure Elytron before deploying the application
    $step = 'Elytron configuration'

    $cli = Join-Path $WildFlyHome 'bin\jboss-cli.bat'
    $elytronConfig = Join-Path $PSScriptRoot 'configure-elytron.cli'

    $env:NOPAUSE = 'true'

    # Wait until WildFly is fully initialized
    $deadline = (Get-Date).AddSeconds(120)

    do {
        $result = & $cli --connect '--command=:read-attribute(name=server-state)' 2>&1

        if ($LASTEXITCODE -eq 0 -and ($result -match '"result" => "running"')) {
            break
        }

        if ((Get-Date) -ge $deadline) {
            throw 'WildFly is not ready.'
        }

        Start-Sleep -Seconds 2
    } while ($true)

    Write-Ok 'WildFly is fully initialized.'


    & $cli --connect "--file=$elytronConfig"

    if ($LASTEXITCODE -ne 0) {
        throw 'Elytron configuration failed.'
    }

    Write-Ok 'Elytron configuration successful.'

    # Step 3: Build server modules.

    $step = 'Server build'

    Write-Step '3' 'Building server modules...' 'Maven resolves the reactor order: Common -> EJB -> Web -> EAR.'

    Invoke-Maven @('-pl', 'ds-finance-bank-ear', '-am', 'clean', 'install')

    if (-not (Test-Path -LiteralPath $ear -PathType Leaf)) {
        throw 'EAR artifact not found after build.'
    }

    Write-Ok 'Server build successful.'


    # Step 4: Deploy the new EAR.

    $step = 'EAR deployment'

    Write-Step '4' 'Deploying EAR to WildFly...' 'Replace the server application and wait for a fresh deployment marker.'

    $target = Join-Path $deployDir $earName
    $deployed = "$target.deployed"
    $failed = "$target.failed"


    # Wait for any ongoing deployment to finish.
    $deadline = (Get-Date).AddSeconds(120)

    if (Test-Path -LiteralPath "$target.skipdeploy") {
        throw 'Automatic deployment is disabled by .skipdeploy.'
    }

    while ($true) {
        $busy = $false

        foreach ($suffix in @('isdeploying', 'isundeploying', 'dodeploy', 'pending')) {
            if (Test-Path -LiteralPath "$target.$suffix") {
                $busy = $true
                break
            }
        }

        if (-not $busy) {
            break
        }

        if ((Get-Date) -ge $deadline) {
            throw 'Timed out waiting for the current deployment.'
        }

        Write-Host '      Waiting for the current deployment to finish...'
        Start-Sleep -Seconds 2
    }

    Write-Ok 'Deployment scanner is ready.'

    $oldDeployed = Get-MarkerTime $deployed
    $oldFailed = Get-MarkerTime $failed

    Write-Host "      Copy-Item $ear -> $target"

    Copy-Item -LiteralPath $ear -Destination $target -Force

    # Request redeployment without deleting the old marker.
    New-Item -Path "$target.dodeploy" -ItemType File -Force | Out-Null

    $deadline = (Get-Date).AddSeconds(120)
    $success = $false

    do {
        $failedTime = Get-MarkerTime $failed

        if ($null -ne $failedTime -and $failedTime -ne $oldFailed) {
            throw "Deployment failed. See $failed and the WildFly server log."
        }

        $newDeployed = Get-MarkerTime $deployed

        if ($null -ne $newDeployed -and
                $newDeployed -ne $oldDeployed -and
                -not (Test-Path -LiteralPath $failed) -and
                -not (Test-Path -LiteralPath "$target.dodeploy") -and
                -not (Test-Path -LiteralPath "$target.isdeploying") -and
                -not (Test-Path -LiteralPath "$target.pending")) {

            $success = $true
            break
        }

        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $deadline)

    if (-not $success) {
        throw 'Timed out waiting for a fresh deployment marker. Check the WildFly log.'
    }

    Write-Ok 'New EAR deployment confirmed.'


    # Step 5: Check WSDL availability.

    $step = 'WSDL readiness'

    Write-Step '5' 'Checking WSDL availability...' 'CXF requires the deployed SOAP contracts before generating client classes.'

    $base = 'http://localhost:8080/ds-finance-bank/ws'

    Wait-Wsdl 'DepotService' "$base/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl=DepotServiceBean.wsdl"

    Wait-Wsdl 'StockService' "$base/StockServiceBeanImpl/StockServiceBeanImpl?wsdl=StockServiceBean.wsdl"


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
    Write-Host 'You can now start the Swing client manually.'

} catch {
    $exitCode = 1

    Write-Host "`n[ERROR] $step : $($_.Exception.Message)" -ForegroundColor Red
    Write-Host '=== BUILD FAILED ===' -ForegroundColor Red

} finally {
    Pop-Location
}

exit $exitCode
