@echo off
chcp 936 > nul
title 编译停车系统服务

set "PROJECT_HOME=%~dp0"
echo 项目目录: "%PROJECT_HOME%"
echo.

echo [1/2] 检查Java和Maven环境...
where java > nul 2>&1
if errorlevel 1 (
    echo 错误: 未找到Java！
    pause
    exit /b 1
)

where mvn > nul 2>&1
if errorlevel 1 (
    echo 错误: 未找到Maven！
    pause
    exit /b 1
)
echo 环境检查通过！
echo.

echo [2/2] 开始顺序编译...
set modules=common eureka-server config-server gateway-service user-service space-service record-service billing-service payment-service report-service system-service

for %%m in (%modules%) do (
    echo 正在编译 %%m ...
    cd /d "%PROJECT_HOME%%%m"
    call mvn clean package -DskipTests -q
    
    if errorlevel 1 (
        echo [失败] %%m
    ) else (
        echo [成功] %%m
    )
    echo.
)

cd /d "%PROJECT_HOME%"
echo ===========================================
echo 编译流程结束！
echo ===========================================
pause