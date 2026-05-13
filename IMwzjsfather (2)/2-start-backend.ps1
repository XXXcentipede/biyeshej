# Start Backend Services
$Host.UI.RawUI.WindowTitle = "Start Parking System Backend"

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "   Starting Parking System Backend" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

$PROJECT_HOME = $PSScriptRoot
Write-Host "[INFO] Project Directory: $PROJECT_HOME" -ForegroundColor Green
Write-Host ""

# Check Java
Write-Host "[1/2] Checking Java Environment..." -ForegroundColor Cyan
$javaCheck = java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Java not found!" -ForegroundColor Red
    Write-Host "Please install Java 11 or higher." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "[OK] Java environment check passed!" -ForegroundColor Green
Write-Host ""

# Create logs directory
$logsDir = Join-Path $PROJECT_HOME "logs"
if (-not (Test-Path $logsDir)) {
    New-Item -ItemType Directory -Path $logsDir | Out-Null
}

# Services to start
$services = @(
    @{Name="Eureka Server"; Jar="eureka-server\target\eureka-server-1.0.0.jar"; Delay=15},
    @{Name="Config Server"; Jar="config-server\target\config-server-1.0.0.jar"; Delay=10},
    @{Name="Gateway Service"; Jar="gateway-service\target\gateway-service-1.0.0.jar"; Delay=10},
    @{Name="User Service"; Jar="user-service\target\user-service-1.0.0.jar"; Delay=8},
    @{Name="Space Service"; Jar="space-service\target\space-service-1.0.0.jar"; Delay=8},
    @{Name="Record Service"; Jar="record-service\target\record-service-1.0.0.jar"; Delay=8},
    @{Name="Billing Service"; Jar="billing-service\target\billing-service-1.0.0.jar"; Delay=8},
    @{Name="Payment Service"; Jar="payment-service\target\payment-service-1.0.0.jar"; Delay=8},
    @{Name="Report Service"; Jar="report-service\target\report-service-1.0.0.jar"; Delay=8},
    @{Name="System Service"; Jar="system-service\target\system-service-1.0.0.jar"; Delay=8}
)

Write-Host "[2/2] Starting Microservices..." -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

$startedServices = @()
$index = 1

foreach ($svc in $services) {
    Write-Host "[$index/10] Starting $($svc.Name)..." -ForegroundColor Yellow
    
    $jarPath = Join-Path $PROJECT_HOME $svc.Jar
    $logPath = Join-Path $logsDir ($svc.Name.Replace(" ", "-") + ".log")
    
    if (-not (Test-Path $jarPath)) {
        Write-Host "  [ERROR] JAR not found: $($svc.Jar)" -ForegroundColor Red
        $index++
        continue
    }
    
    $proc = Start-Process -FilePath "java" -ArgumentList "-jar", $jarPath -WorkingDirectory $PROJECT_HOME -RedirectStandardOutput $logPath -WindowStyle Hidden -PassThru
    
    Write-Host "  [Starting] PID: $($proc.Id)" -ForegroundColor Cyan
    
    $startedServices += @{Name=$svc.Name; Process=$proc}
    
    Write-Host "  Waiting $($svc.Delay) seconds..." -ForegroundColor Gray
    Start-Sleep -Seconds $svc.Delay
    
    if (-not $proc.HasExited) {
        Write-Host "  [OK] $($svc.Name) started!" -ForegroundColor Green
    } else {
        Write-Host "  [WARN] $($svc.Name) may have failed" -ForegroundColor Yellow
    }
    
    Write-Host ""
    $index++
}

Write-Host "===========================================" -ForegroundColor Green
Write-Host "All backend services started!" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Access URLs:" -ForegroundColor Cyan
Write-Host "- Eureka: http://localhost:8761" -ForegroundColor Yellow
Write-Host "- Gateway: http://localhost:9000" -ForegroundColor Yellow
Write-Host "- Frontend: run 3-启动前端.ps1" -ForegroundColor Yellow
Write-Host ""
Write-Host "Log files: $logsDir\" -ForegroundColor Cyan
Write-Host ""
Write-Host "Running services:" -ForegroundColor Cyan
foreach ($s in $startedServices) {
    $status = if ($s.Process.HasExited) { "Stopped" } else { "Running" }
    $color = if ($s.Process.HasExited) { "Red" } else { "Green" }
    Write-Host "  - $($s.Name) (PID: $($s.Process.Id)) - $status" -ForegroundColor $color
}
Write-Host ""
Write-Host "Note: Services are running in background" -ForegroundColor Yellow
Write-Host "      To stop: taskkill /F /IM java.exe" -ForegroundColor Yellow
Write-Host ""
Read-Host "Press Enter to close this window"