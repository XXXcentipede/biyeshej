# 初始化数据库 PowerShell 脚本
# 创建 parking_system 数据库并导入表结构

$Host.UI.RawUI.WindowTitle = "初始化停车系统数据库"

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "   初始化停车系统数据库" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# 配置
$DB_NAME = "parking_system"
$SQL_FILE = Join-Path $PSScriptRoot "parking_system.sql"
$MYSQL_PATH = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"

# 检查 MySQL 是否安装
if (-not (Test-Path $MYSQL_PATH)) {
    Write-Host "[错误] 未找到 MySQL！" -ForegroundColor Red
    Write-Host "请确认 MySQL 8.0 已正确安装。" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host "[信息] MySQL 路径: $MYSQL_PATH" -ForegroundColor Green
Write-Host ""

# 检查 SQL 文件是否存在
if (-not (Test-Path $SQL_FILE)) {
    Write-Host "[错误] 未找到 SQL 文件: $SQL_FILE" -ForegroundColor Red
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host "[信息] SQL 文件: $SQL_FILE" -ForegroundColor Green
Write-Host ""

# 获取 MySQL root 密码
Write-Host "请输入 MySQL root 用户密码:" -ForegroundColor Yellow
$DB_PASSWORD = Read-Host -AsSecureString "密码"
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($DB_PASSWORD)
$PLAIN_PASSWORD = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host ""
Write-Host "[1/3] 正在创建数据库..." -ForegroundColor Cyan

# 创建数据库
try {
    $createDbSql = "CREATE DATABASE IF NOT EXISTS $DB_NAME CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    $createDbResult = & $MYSQL_PATH -u root -p$PLAIN_PASSWORD -e $createDbSql 2>&1
    
    if ($LASTEXITCODE -ne 0) {
        throw "创建数据库失败"
    }
    
    Write-Host "[成功] 数据库 '$DB_NAME' 创建成功！" -ForegroundColor Green
} catch {
    Write-Host "[错误] 创建数据库失败！" -ForegroundColor Red
    Write-Host "错误信息: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "可能的解决方案:" -ForegroundColor Yellow
    Write-Host "1. 检查 MySQL 服务是否已启动" -ForegroundColor Yellow
    Write-Host "2. 确认 root 密码是否正确" -ForegroundColor Yellow
    Write-Host "3. 检查 MySQL 端口 3306 是否被占用" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "[2/3] 正在导入表结构..." -ForegroundColor Cyan

# 导入 SQL 文件
try {
    $importResult = & $MYSQL_PATH -u root -p$PLAIN_PASSWORD $DB_NAME -e "source $SQL_FILE" 2>&1
    
    if ($LASTEXITCODE -ne 0) {
        # 尝试另一种方式导入
        $importResult = Get-Content $SQL_FILE | & $MYSQL_PATH -u root -p$PLAIN_PASSWORD $DB_NAME 2>&1
        
        if ($LASTEXITCODE -ne 0) {
            throw "导入 SQL 失败"
        }
    }
    
    Write-Host "[成功] 表结构导入成功！" -ForegroundColor Green
} catch {
    Write-Host "[错误] 导入表结构失败！" -ForegroundColor Red
    Write-Host "错误信息: $_" -ForegroundColor Red
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "[3/3] 正在验证数据库..." -ForegroundColor Cyan

# 验证数据库
try {
    $verifySql = "SHOW TABLES;"
    $tables = & $MYSQL_PATH -u root -p$PLAIN_PASSWORD $DB_NAME -e $verifySql 2>&1
    
    Write-Host "[成功] 数据库验证通过！" -ForegroundColor Green
    Write-Host ""
    Write-Host "数据库中的表:" -ForegroundColor Cyan
    Write-Host $tables -ForegroundColor White
} catch {
    Write-Host "[警告] 数据库验证失败，但可能已成功创建。" -ForegroundColor Yellow
}

# 清理密码变量
$PLAIN_PASSWORD = $null
[System.GC]::Collect()

Write-Host ""
Write-Host "===========================================" -ForegroundColor Green
Write-Host "数据库初始化完成！" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green
Write-Host ""
Write-Host "数据库名称: $DB_NAME" -ForegroundColor Cyan
Write-Host "用户名: root" -ForegroundColor Cyan
Write-Host "密码: (您输入的密码)" -ForegroundColor Cyan
Write-Host ""
Write-Host "接下来请执行:" -ForegroundColor Yellow
Write-Host "1. 运行 .\2-启动后端.bat 启动后端服务" -ForegroundColor Yellow
Write-Host "2. 运行 .\3-启动前端.ps1 启动前端项目" -ForegroundColor Yellow
Write-Host ""
Read-Host "按 Enter 键退出"
