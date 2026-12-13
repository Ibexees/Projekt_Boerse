# Configure the local client TLS truststore
$step = 'TLS configuration'

$serverKeystore = Join-Path $WildFlyHome 'standalone\configuration\application.keystore'
$tlsDir = Join-Path $HOME '.ds-finance-bank'
$certificate = Join-Path $tlsDir 'server.crt'
$trustStore = Join-Path $tlsDir 'truststore.p12'
$tempStore = Join-Path $tlsDir "$([guid]::NewGuid()).p12"

New-Item -ItemType Directory -Path $tlsDir -Force | Out-Null

# Trigger certificate generation on a fresh WildFly installation
if (-not (Test-Path -LiteralPath $serverKeystore)) {
    & keytool -printcert -sslserver localhost:8443 | Out-Null
}

if (-not (Test-Path -LiteralPath $serverKeystore)) {
    throw 'WildFly application keystore not found.'
}

# Export the public certificate from the local server keystore
& keytool -exportcert -rfc `
    -alias server `
    -keystore $serverKeystore `
    -storepass password `
    -file $certificate

if ($LASTEXITCODE -ne 0) {
    throw 'Certificate export failed.'
}

try {
    # Create a dedicated client truststore
    & keytool -importcert -noprompt `
        -alias bank-server `
        -file $certificate `
        -keystore $tempStore `
        -storetype PKCS12 `
        -storepass password

    if ($LASTEXITCODE -ne 0) {
        throw 'Truststore creation failed.'
    }

    # Replace the previous project-specific truststore
    Copy-Item -LiteralPath $tempStore -Destination $trustStore -Force

    Write-Ok 'Client TLS truststore configured.'
} finally {
    if (Test-Path -LiteralPath $tempStore) {
        Remove-Item -LiteralPath $tempStore -Force
    }
}