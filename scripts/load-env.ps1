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
    if ($line -match '^\s*(?:export\s+)?(TRADING_USERNAME|TRADING_PASSWORD|BANK_EMPLOYEE_USERNAME|BANK_EMPLOYEE_PASSWORD|WILDFLY_PATH)\s*=\s*(.*?)\s*$') {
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
    'BANK_EMPLOYEE_PASSWORD',
    'WILDFLY_PATH'
)) {
    if ([string]::IsNullOrWhiteSpace($credentials[$name])) {
        throw "Missing $name in .env."
    }

    [Environment]::SetEnvironmentVariable(
            $name, $credentials[$name], 'Process'
    )
}

Write-Ok 'Trading and employee credentials loaded without displaying their values.'
Write-Ok "WildFly found: $wildflyPath"