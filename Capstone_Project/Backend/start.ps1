param([switch]$SkipBuild)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (-not $SkipBuild) {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { & mvn -B clean package }
    else { & .\mvnw.cmd -B clean package }
    if ($LASTEXITCODE -ne 0) { throw "Maven build failed" }
}
New-Item -ItemType Directory -Force -Path "runtime\logs" | Out-Null
$modules = @(
    @("AuthService","auth-service"), @("PassengerService","passenger-service"),
    @("BusService","bus-service"), @("RouteService","route-service"),
    @("BookingService","booking-service"), @("PaymentService","payment-service"),
    @("NotificationService","notification-service"), @("GatewayService","gateway-service")
)
$processes = @()
try {
    foreach ($module in $modules) {
        $jar = Join-Path $PSScriptRoot "$($module[0])\target\$($module[1])-1.0.0.jar"
        if (-not (Test-Path $jar)) { throw "Missing $jar; run the build first." }
        $processes += Start-Process -FilePath java -ArgumentList @("-Xms32m","-Xmx192m","-jar",('"' + $jar + '"')) -WorkingDirectory $PSScriptRoot -RedirectStandardOutput "runtime\logs\$($module[0]).log" -RedirectStandardError "runtime\logs\$($module[0]).err.log" -PassThru -NoNewWindow
    }
    Write-Host "Waiting for all Spring Boot services..."
    $ready = $false
    for ($i = 0; $i -lt 120; $i++) {
        $ready = $true
        foreach ($port in 8080..8087) {
            try { $null = Invoke-RestMethod "http://127.0.0.1:$port/health" -TimeoutSec 2 }
            catch { $ready = $false; break }
        }
        if ($ready) { break }
        Start-Sleep -Seconds 1
    }
    if (-not $ready) { throw "Startup timed out. Check runtime\logs and ensure ports 8080-8087 are free." }
    Write-Host "BusRise is running at http://localhost:8080" -ForegroundColor Green
    Write-Host "Press Ctrl+C to stop the services."
    while ($true) { Start-Sleep -Seconds 2 }
}
finally {
    foreach ($p in $processes) { if (-not $p.HasExited) { Stop-Process -Id $p.Id -ErrorAction SilentlyContinue } }
}
