# 启动停车系统后端服务
$Host.UI.RawUI.WindowTitle = "启动停车系统后端服务"

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "   启动分布式停车管理系统后端" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

$PROJECT_HOME = $PSScriptRoot
Write-Host "[信息] 项目目录: $PROJECT_HOME" -ForegroundColor Green
Write-Host ""

# 检查Java环境
Write-Host "[1/2] 检查Java环境..." -ForegroundColor Cyan
$javaVersion = java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "[错误] 未找到Java！" -ForegroundColor Red
    Write-Host "请安装Java 11或更高版本。" -ForegroundColor Yellow
    Read-Host "按 Enter 键退出"
    exit 1
}
Write-Host "[成功] Java环境检查通过！" -ForegroundColor Green
Write-Host ""

# 创建日志目录
$logsDir = Join-Path $PROJECT_HOME "logs"
if (-not (Test-Path $logsDir)) {
    New-Item -ItemType Directory -Path $logsDir | Out-Null
}

# 定义服务列表
$services = @(
    @{Name="Eureka Server"; Jar="eureka-server\target\eureka-server-1.0.0.jar"; Log="eureka-server.log"; Delay=15},
    @{Name="Config Server"; Jar="config-server\target\config-server-1.0.0.jar"; Log="config-server.log"; Delay=10},
    @{Name="Gateway Service"; Jar="gateway-service\target\gateway-service-1.0.0.jar"; Log="gateway-service.log"; Delay=10},
    @{Name="User Service"; Jar="user-service\target\user-service-1.0.0.jar"; Log="user-service.log"; Delay=8},
    @{Name="Space Service"; Jar="space-service\target\space-service-1.0.0.jar"; Log="space-service.log"; Delay=8},
    @{Name="Record Service"; Jar="record-service\target\record-service-1.0.0.jar"; Log="record-service.log"; Delay=8},
    @{Name="Billing Service"; Jar="billing-service\target\billing-service-1.0.0.jar"; Log="billing-service.log"; Delay=8},
    @{Name="Payment Service"; Jar="payment-service\target\payment-service-1.0.0.jar"; Log="payment-service.log"; Delay=8},
    @{Name="Report Service"; Jar="report-service\target\report-service-1.0.0.jar"; Log="report-service.log"; Delay=8},
    @{Name="System Service"; Jar="system-service\target\system-service-1.0.0.jar"; Log="system-service.log"; Delay=8}
)

Write-Host "[2/2] 正在启动微服务..." -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

$startedServices = @()
$index = 1
$total = $services.Count

foreach ($service in $services) {
    Write-Host "[$index/$total] 正在启动 $($service.Name)..." -ForegroundColor Yellow
    
    $jarPath = Join-Path $PROJECT_HOME $service.Jar
    $logPath = Join-Path $logsDir $service.Log
    $errorLogPath = Join-Path $logsDir ($service.Log.Replace(".log", "-error.log"))
    
    if (-not (Test-Path $jarPath)) {
        Write-Host "  [错误] 未找到JAR文件: $($service.Jar)" -ForegroundColor Red
        $index++
        continue
    }
    
    $process = Start-Process -FilePath "java" `
        -ArgumentList "-jar", $jarPath `
        -WorkingDirectory $PROJECT_HOME `
        -RedirectStandardOutput $logPath `
        -RedirectStandardError $errorLogPath `
        -WindowStyle Hidden `
        -PassThru
    
    Write-Host "  [启动中] PID: $($process.Id)" -ForegroundColor Cyan
    
    $startedServices += @{
        Name = $service.Name
        Process = $process
    }
    
    Write-Host "  等待 $($service.Delay) 秒..." -ForegroundColor Gray
    Start-Sleep -Seconds $service.Delay
    
    if (-not $process.HasExited) {
        Write-Host "  [成功] $($service.Name) 已启动！" -ForegroundColor Green
    } else {
        Write-Host "  [警告] $($service.Name) 可能启动失败" -ForegroundColor Yellow
    }
    
    Write-Host ""
    $index++
}

Write-Host "===========================================" -ForegroundColor Green
Write-Host "所有后端服务启动指令已发出！" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green
Write-Host ""
Write-Host "访问地址：" -ForegroundColor Cyan
Write-Host "- Eureka注册中心: http://localhost:8761" -ForegroundColor Yellow
Write-Host "- API网关: http://localhost:9000" -ForegroundColor Yellow
Write-Host "- 前端需要单独运行: 3-启动前端.ps1" -ForegroundColor Yellow
Write-Host ""
Write-Host "日志文件位置: $logsDir\" -ForegroundColor Cyan
Write-Host ""
Write-Host "已启动的服务:" -ForegroundColor Cyan
foreach ($svc in $startedServices) {
    $status = if ($svc.Process.HasExited) { "已停止" } else { "运行中" }
    $color = if ($svc.Process.HasExited) { "Red" } else { "Green" }
    Write-Host "  - $($svc.Name) (PID: $($svc.Process.Id)) - $status" -ForegroundColor $color
}
Write-Host ""
Write-Host "提示: 服务在后台运行" -ForegroundColor Yellow
Write-Host "      如需停止服务，请运行: taskkill /F /IM java.exe" -ForegroundColor Yellow
Write-Host ""
Read-Host "按 Enter 键关闭此窗口"
