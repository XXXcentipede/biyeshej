﻿@echo off
chcp 65001 > nul
title 启动停车系统前端
echo ===========================================
echo   启动分布式停车管理系统前端
echo ===========================================
echo.

set FRONTEND_DIR=%~dp0parking-system-frontend

:: 检查前端目录是否存在
if not exist "%FRONTEND_DIR%" (
    echo [错误] 未找到前端目录 "%FRONTEND_DIR%"
    echo 请检查文件夹名称是否正确！
    echo.
    echo 当前目录内容：
    dir /b "%~dp0"
    echo.
    pause
    exit /b 1
)

cd "%FRONTEND_DIR%"
echo [信息] 前端目录: %CD%
echo.

echo [1/3] 检查Node.js环境...
where node > nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Node.js！
    echo 请安装Node.js 16或更高版本。
    echo 下载地址: https://nodejs.org/
    echo.
    pause
    exit /b 1
)
node --version
echo [成功] Node.js环境检查通过！
echo.

echo [2/3] 检查npm环境...
where npm > nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到npm！
    echo 请安装Node.js 16或更高版本。
    echo.
    pause
    exit /b 1
)
npm --version
echo [成功] npm环境检查通过！
echo.

echo [3/3] 检查依赖...
if not exist "node_modules" (
    echo [信息] 正在安装前端依赖...
    echo 这可能需要几分钟时间，请耐心等待...
    echo.
    call npm install --registry=https://registry.npmmirror.com
    if %errorlevel% neq 0 (
        echo [错误] 依赖安装失败！
        echo.
        echo 可能的解决方案：
        echo 1. 检查网络连接
        echo 2. 尝试手动运行: npm install
        echo 3. 清除npm缓存: npm cache clean --force
        echo.
        pause
        exit /b 1
    )
    echo [成功] 依赖安装成功！
) else (
    echo [信息] 依赖已存在，跳过安装。
)

echo.
echo ===========================================
echo 前端正在启动...
echo 访问地址: http://localhost:5173
echo 按 Ctrl+C 可停止服务
echo ===========================================
echo.

call npm run dev
if %errorlevel% neq 0 (
    echo.
    echo [错误] 前端启动失败！
    echo.
    echo 可能的解决方案：
    echo 1. 检查package.json中的scripts配置
    echo 2. 尝试删除node_modules后重新安装依赖
    echo 3. 检查是否有端口冲突（5173端口被占用）
    echo.
    pause
    exit /b 1
)

echo.
echo [信息] 前端服务已停止
cd "%~dp0"
pause
