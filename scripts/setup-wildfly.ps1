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