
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