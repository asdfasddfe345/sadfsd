<#
Starts the full stack: Eureka, microservices, API gateway, and Angular app.

Usage:
  1) Open PowerShell in the repo root
  2) Run:  ./scripts/start-all.ps1

Prerequisites:
  - JDK 17+ on PATH
  - Node.js 18+ and npm
  - MySQL running locally with user/password root/root
  - Ports free: 8761, 1111, 2222, 3333, 8080, 4200
#>

param(
  [int]$WaitTimeoutSec = 120
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Write-Info($msg)  { Write-Host "[INFO ] $msg" -ForegroundColor Cyan }
function Write-Warn($msg)  { Write-Host "[WARN ] $msg" -ForegroundColor Yellow }
function Write-Error2($msg){ Write-Host "[ERROR] $msg" -ForegroundColor Red }

function Test-PortOpen {
  param(
    [Parameter(Mandatory=$true)][int]$Port,
    [string]$TargetHost = '127.0.0.1'
  )
  try {
    $client = [Net.Sockets.TcpClient]::new()
    $iar = $client.BeginConnect($TargetHost, $Port, $null, $null)
    if (-not $iar.AsyncWaitHandle.WaitOne(500)) { return $false }
    $client.EndConnect($iar)
    $client.Close()
    return $true
  } catch { return $false } finally { if ($client) { $client.Dispose() } }
}

function Wait-ForPort {
  param(
    [Parameter(Mandatory=$true)][int]$Port,
    [string]$Name = "service",
    [int]$TimeoutSec = 60
  )
  $sw = [Diagnostics.Stopwatch]::StartNew()
  while ($sw.Elapsed.TotalSeconds -lt $TimeoutSec) {
    if (Test-PortOpen -Port $Port) { Write-Info "$Name is up on :$Port"; return $true }
    Start-Sleep -Milliseconds 500
  }
  Write-Warn "Timeout waiting for $Name on :$Port"
  return $false
}

function Start-Proc {
  param(
    [Parameter(Mandatory=$true)][string]$Name,
    [Parameter(Mandatory=$true)][string]$WorkDir,
    [Parameter(Mandatory=$true)][string]$FilePath,
    [string]$Args = ''
  )
  Write-Info "Starting $Name ..."
  $psi = New-Object System.Diagnostics.ProcessStartInfo
  $psi.FileName = $FilePath
  $psi.Arguments = $Args
  $psi.WorkingDirectory = $WorkDir
  $psi.UseShellExecute = $true   # open in new window
  [void][System.Diagnostics.Process]::Start($psi)
}

# Paths (quote-safe; note the apostrophe in Capstone-BankOfApi's)
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$eurekaPath = Join-Path $root "Capstone-BankOfApi's/eureka-server"
$gatewayPath = Join-Path $root "Capstone-BankOfApi's/api-gateway"
$userSvcPath = Join-Path $root "Capstone-BankOfApi's/user-service"
$acctSvcPath = Join-Path $root "Capstone-BankOfApi's/account-service"
$txnSvcPath  = Join-Path $root "Capstone-BankOfApi's/transaction-service"
$fePath      = Join-Path $root 'Capstone-FrontEnd/BankOfApis'

# 1) Eureka Server
Start-Proc -Name 'Eureka Server' -WorkDir $eurekaPath -FilePath 'mvnw.cmd' -Args 'spring-boot:run'
[void](Wait-ForPort -Port 8761 -Name 'Eureka' -TimeoutSec $WaitTimeoutSec)

# 2) Backend services (can start in parallel after Eureka)
Start-Proc -Name 'User Service'         -WorkDir $userSvcPath -FilePath 'mvnw.cmd' -Args 'spring-boot:run'
Start-Proc -Name 'Account Service'      -WorkDir $acctSvcPath -FilePath 'mvnw.cmd' -Args 'spring-boot:run'
Start-Proc -Name 'Transaction Service'  -WorkDir $txnSvcPath  -FilePath 'mvnw.cmd' -Args 'spring-boot:run'

# Optionally wait for their ports
[void](Wait-ForPort -Port 1111 -Name 'User Service' -TimeoutSec $WaitTimeoutSec)
[void](Wait-ForPort -Port 2222 -Name 'Account Service' -TimeoutSec $WaitTimeoutSec)
[void](Wait-ForPort -Port 3333 -Name 'Transaction Service' -TimeoutSec $WaitTimeoutSec)

# 3) API Gateway
Start-Proc -Name 'API Gateway' -WorkDir $gatewayPath -FilePath 'mvnw.cmd' -Args 'spring-boot:run'
[void](Wait-ForPort -Port 8080 -Name 'API Gateway' -TimeoutSec $WaitTimeoutSec)

# 4) Frontend
if (-not (Test-Path (Join-Path $fePath 'node_modules'))) {
  Write-Info 'Installing frontend dependencies (npm install)...'
  Start-Proc -Name 'Frontend npm install' -WorkDir $fePath -FilePath 'npm' -Args 'install'
  Write-Info 'Give npm install a moment to finish before ng serve starts.'
}
Start-Proc -Name 'Angular Dev Server' -WorkDir $fePath -FilePath 'npm' -Args 'start'

Write-Host "\nAll processes launched. Open:"
Write-Host "  - Eureka Dashboard:   http://localhost:8761" -ForegroundColor Green
Write-Host "  - API Gateway:        http://localhost:8080" -ForegroundColor Green
Write-Host "  - Angular Frontend:   http://localhost:4200" -ForegroundColor Green
