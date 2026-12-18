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