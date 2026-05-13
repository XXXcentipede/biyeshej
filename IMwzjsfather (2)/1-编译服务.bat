﻿@echo off
chcp 65001 > nul
setlocal enabledelayedexpansion
title 编译停车系统服务
echo ===========================================
echo   编译分布式停车管理系统
echo ===========================================
echo.

set PROJECT_HOME=%~dp0
echo 项目目录: %PROJECT_HOME%
echo.

echo [1/2] 检查Java和Maven环境...
where java > nul 2>&1
if !errorlevel! neq 0 (
    echo 错误: 未找到Java！
    echo 请安装Java 11或更高版本。
    pause
    exit /b 1
)

where mvn > nul 2>&1
if !errorlevel! neq 0 (
    echo 错误: 未找到Maven！
    echo 请安装Maven 3.6或更高版本。
    pause
    exit /b 1
)
echo 环境检查通过！
echo.

echo [2/2] 开始编译所有模块...
echo ===========================================
echo.

set modules=common eureka-server config-server gateway-service user-service space-service record-service billing-service payment-service report-service system-service
set index=1
set total=11
set has_error=0

for %%m in (%modules%) do (
    echo [!index!/%total%] 正在编译 %%m...
    cd "%PROJECT_HOME%%%m"
    call mvn clean package -DskipTests -q
    if !errorlevel! equ 0 (
        echo [成功] %%m 编译完成！
    ) else (
        echo [失败] %%m 编译失败！
        set has_error=1
    )
    echo.
    set /a index+=1
)

cd "%PROJECT_HOME%"
echo ===========================================
if !has_error! equ 0 (
    echo 所有模块编译完成！
    echo.
    echo 现在可以运行 2-启动后端.bat 启动服务
) else (
    echo 部分模块编译失败，请检查错误信息！
)
echo ===========================================
pause
