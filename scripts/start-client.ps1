$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$target = Join-Path $root 'ds-finance-bank-client\target'
$clientJar = Join-Path $target 'ds-finance-bank-client-2.0-SNAPSHOT.jar'
$lib = Join-Path $target 'lib\*'
$trustStore = Join-Path $HOME '.ds-finance-bank\truststore.p12'

# Verify required client files
foreach ($file in @($clientJar, $trustStore)) {
    if (-not (Test-Path -LiteralPath $file -PathType Leaf)) {
        throw "Missing file: $file. Run build.ps1 first."
    }
}

# Start the Swing client with TLS configuration
& java `
    "-Djavax.net.ssl.trustStore=$trustStore" `
    '-Djavax.net.ssl.trustStorePassword=password' `
    '-Djavax.net.ssl.trustStoreType=PKCS12' `
    -cp "$clientJar;$lib" `
    net.froihofer.dsfinance.bank.client.BankClient

exit $LASTEXITCODE