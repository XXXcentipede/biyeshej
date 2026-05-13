﻿@echo off
chcp 65001 > nul
title 启动停车系统后端
echo ===========================================
echo   启动分布式停车管理系统后端
echo ===========================================
echo.

set PROJECT_HOME=%~dp0
echo 项目目录: %PROJECT_HOME%
echo.

echo [1/2] 检查Java环境...
where java > nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java！
    echo 请安装Java 11或更高版本。
    echo.
    pause
    exit /b 1
)
echo Java环境检查通过！
echo.

if not exist "%PROJECT_HOME%logs" mkdir "%PROJECT_HOME%logs"

echo [2/2] 正在启动微服务...
echo ===========================================
echo 启动顺序:
echo 1. Eureka Server (服务注册中心)
echo 2. Config Server (配置中心)
echo 3. Gateway Service (API网关)
echo 4. User Service (用户服务)
echo 5. Space Service (车位服务)
echo 6. Record Service (停车记录服务)
echo 7. Billing Service (计费服务)
echo 8. Payment Service (支付服务)
echo 9. Report Service (报表服务)
echo 10. System Service (系统服务)
echo ===========================================
echo.

echo [1/10] 启动 Eureka Server...
start "Eureka Server" /min cmd /c "java -jar ""%PROJECT_HOME%eureka-server\target\eureka-server-1.0.0.jar"" > ""%PROJECT_HOME%logs\eureka-server.log"" 2>&1"
echo Eureka Server 已启动，日志: logs\eureka-server.log
timeout /t 15 /nobreak > nul
echo.

echo [2/10] 启动 Config Server...
start "Config Server" /min cmd /c "java -jar ""%PROJECT_HOME%config-server\target\config-server-1.0.0.jar"" > ""%PROJECT_HOME%logs\config-server.log"" 2>&1"
echo Config Server 已启动，日志: logs\config-server.log
timeout /t 10 /nobreak > nul
echo.

echo [3/10] 启动 Gateway Service...
start "Gateway Service" /min cmd /c "java -jar ""%PROJECT_HOME%gateway-service\target\gateway-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\gateway-service.log"" 2>&1"
echo Gateway Service 已启动，日志: logs\gateway-service.log
timeout /t 10 /nobreak > nul
echo.

echo [4/10] 启动 User Service...
start "User Service" /min cmd /c "java -jar ""%PROJECT_HOME%user-service\target\user-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\user-service.log"" 2>&1"
echo User Service 已启动，日志: logs\user-service.log
timeout /t 8 /nobreak > nul
echo.

echo [5/10] 启动 Space Service...
start "Space Service" /min cmd /c "java -jar ""%PROJECT_HOME%space-service\target\space-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\space-service.log"" 2>&1"
echo Space Service 已启动，日志: logs\space-service.log
timeout /t 8 /nobreak > nul
echo.

echo [6/10] 启动 Record Service...
start "Record Service" /min cmd /c "java -jar ""%PROJECT_HOME%record-service\target\record-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\record-service.log"" 2>&1"
echo Record Service 已启动，日志: logs\record-service.log
timeout /t 8 /nobreak > nul
echo.

echo [7/10] 启动 Billing Service...
start "Billing Service" /min cmd /c "java -jar ""%PROJECT_HOME%billing-service\target\billing-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\billing-service.log"" 2>&1"
echo Billing Service 已启动，日志: logs\billing-service.log
timeout /t 8 /nobreak > nul
echo.

echo [8/10] 启动 Payment Service...
start "Payment Service" /min cmd /c "java -jar ""%PROJECT_HOME%payment-service\target\payment-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\payment-service.log"" 2>&1"
echo Payment Service 已启动，日志: logs\payment-service.log
timeout /t 8 /nobreak > nul
echo.

echo [9/10] 启动 Report Service...
start "Report Service" /min cmd /c "java -jar ""%PROJECT_HOME%report-service\target\report-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\report-service.log"" 2>&1"
echo Report Service 已启动，日志: logs\report-service.log
timeout /t 8 /nobreak > nul
echo.

echo [10/10] 启动 System Service...
start "System Service" /min cmd /c "java -jar ""%PROJECT_HOME%system-service\target\system-service-1.0.0.jar"" > ""%PROJECT_HOME%logs\system-service.log"" 2>&1"
echo System Service 已启动，日志: logs\system-service.log
timeout /t 8 /nobreak > nul
echo.

echo ===========================================
echo 所有后端服务启动指令已发出！
echo ===========================================
echo 访问地址：
echo - Eureka注册中心: http://localhost:8761
echo - API网关: http://localhost:9000
echo - 前端需要单独运行: 3-启动前端.bat
echo.
echo 日志文件位置: %PROJECT_HOME%logs\
echo.
echo 提示: 服务在后台独立窗口运行，如需停止服务请关闭对应的 Java 窗口
echo.
pause
