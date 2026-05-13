# 启动停车系统前端 PowerShell 脚本
# 编码: UTF-8 with BOM (PowerShell 推荐)

$Host.UI.RawUI.WindowTitle = "启动停车系统前端"

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "   启动分布式停车管理系统前端" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# 设置前端目录
$FRONTEND_DIR = Join-Path $PSScriptRoot "parking-system-frontend"

# 检查前端目录是否存在
if (-not (Test-Path $FRONTEND_DIR)) {
    Write-Host "[错误] 未找到前端目录: $FRONTEND_DIR" -ForegroundColor Red
    Write-Host "请检查文件夹名称是否正确!" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "当前目录内容:"
    Get-ChildItem $PSScriptRoot | ForEach-Object { Write-Host "  - $($_.Name)" }
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

# 切换到前端目录
Set-Location $FRONTEND_DIR
Write-Host "[信息] 前端目录: $(Get-Location)" -ForegroundColor Green
Write-Host ""

# 步骤1: 检查 Node.js 环境
Write-Host "[1/3] 检查Node.js环境..." -ForegroundColor Cyan
try {
    $nodeVersion = node --version 2>$null
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrEmpty($nodeVersion)) {
        throw "Node.js not found"
    }
    Write-Host $nodeVersion -ForegroundColor White
    Write-Host "[成功] Node.js环境检查通过!" -ForegroundColor Green
} catch {
    Write-Host "[错误] 未找到Node.js!" -ForegroundColor Red
    Write-Host "请安装Node.js 16或更高版本。" -ForegroundColor Yellow
    Write-Host "下载地址: https://nodejs.org/" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}
Write-Host ""

# 步骤2: 检查 npm 环境
Write-Host "[2/3] 检查npm环境..." -ForegroundColor Cyan
try {
    $npmVersion = npm --version 2>$null
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrEmpty($npmVersion)) {
        throw "npm not found"
    }
    Write-Host $npmVersion -ForegroundColor White
    Write-Host "[成功] npm环境检查通过!" -ForegroundColor Green
} catch {
    Write-Host "[错误] 未找到npm!" -ForegroundColor Red
    Write-Host "请安装Node.js 16或更高版本。" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}
Write-Host ""

# 步骤3: 检查依赖
Write-Host "[3/3] 检查依赖..." -ForegroundColor Cyan
$nodeModulesPath = Join-Path $FRONTEND_DIR "node_modules"
if (-not (Test-Path $nodeModulesPath)) {
    Write-Host "[信息] 正在安装前端依赖..." -ForegroundColor Yellow
    Write-Host "这可能需要几分钟时间，请耐心等待..." -ForegroundColor Yellow
    Write-Host ""
    
    # 使用国内镜像源加速
    npm install --registry=https://registry.npmmirror.com
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[错误] 依赖安装失败!" -ForegroundColor Red
        Write-Host ""
        Write-Host "可能的解决方案:" -ForegroundColor Yellow
        Write-Host "1. 检查网络连接" -ForegroundColor Yellow
        Write-Host "2. 尝试手动运行: npm install" -ForegroundColor Yellow
        Write-Host "3. 清除npm缓存: npm cache clean --force" -ForegroundColor Yellow
        Write-Host ""
        Read-Host "按 Enter 键退出"
        exit 1
    }
    Write-Host "[成功] 依赖安装成功!" -ForegroundColor Green
} else {
    Write-Host "[信息] 依赖已存在，跳过安装。" -ForegroundColor Green
}
Write-Host ""

# 启动前端服务
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "前端正在启动..." -ForegroundColor Green
Write-Host "访问地址: http://localhost:5173" -ForegroundColor Yellow
Write-Host "按 Ctrl+C 可停止服务" -ForegroundColor Yellow
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

try {
    npm run dev
    
    if ($LASTEXITCODE -ne 0) {
        throw "npm run dev failed"
    }
} catch {
    Write-Host ""
    Write-Host "[错误] 前端启动失败!" -ForegroundColor Red
    Write-Host ""
    Write-Host "可能的解决方案:" -ForegroundColor Yellow
    Write-Host "1. 检查package.json中的scripts配置" -ForegroundColor Yellow
    Write-Host "2. 尝试删除node_modules后重新安装依赖" -ForegroundColor Yellow
    Write-Host "3. 检查是否有端口冲突(5173端口被占用)" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "[信息] 前端服务已停止" -ForegroundColor Green
Set-Location $PSScriptRoot
Read-Host "按 Enter 键退出"