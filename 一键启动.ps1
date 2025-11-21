# 眼健康平台 - 一键启动脚本 (PowerShell)
# 编码：UTF-8

$ErrorActionPreference = "Stop"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  眼健康平台 - 一键启动脚本" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $PROJECT_ROOT

# 检查Docker是否运行
Write-Host "[1/2] 检查 Docker 并启动 Redis..." -ForegroundColor Yellow
try {
    docker ps | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "   ❌ Docker 未运行，请先启动 Docker Desktop" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
    Write-Host "   ✅ Docker 运行正常" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Docker 未安装或未运行" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

# 检查并启动 Redis
Write-Host "   检查 Redis 容器..." -ForegroundColor Gray
$redisExists = docker ps -a 2>&1 | Select-String "eye-health-redis"
$redisRunning = docker ps 2>&1 | Select-String "eye-health-redis"

if (-not $redisExists) {
    Write-Host "   正在创建 Redis 容器..." -ForegroundColor Yellow
    docker run -d -p 6379:6379 --name eye-health-redis redis:7-alpine
    if ($LASTEXITCODE -ne 0) {
        Write-Host "   ❌ Redis 容器启动失败" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
    Write-Host "   ✅ Redis 容器已创建" -ForegroundColor Green
} elseif (-not $redisRunning) {
    Write-Host "   正在启动 Redis 容器..." -ForegroundColor Yellow
    docker start eye-health-redis
    if ($LASTEXITCODE -ne 0) {
        Write-Host "   ❌ Redis 容器启动失败" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
    Write-Host "   ✅ Redis 容器已启动" -ForegroundColor Green
} else {
    Write-Host "   ✅ Redis 容器运行中" -ForegroundColor Green
}

# 启动前端管理后台
Write-Host ""
Write-Host "[2/2] 启动前端管理后台..." -ForegroundColor Yellow
$frontendPath = Join-Path $PROJECT_ROOT "eye-health-platform-admin"

if (-not (Test-Path (Join-Path $frontendPath "package.json"))) {
    Write-Host "   ❌ 找不到 package.json，请检查项目路径" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

# 使用 Start-Process 在新窗口中启动前端
Write-Host "   正在启动前端开发服务器..." -ForegroundColor Gray
$process = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c", "cd /d `"$frontendPath`" && npm run dev" `
    -WindowStyle Normal `
    -PassThru `
    -WorkingDirectory $frontendPath

if ($process) {
    Write-Host "   ✅ 前端管理后台启动中（端口: 5172）" -ForegroundColor Green
    Write-Host "   ℹ️  前端服务运行在新窗口中（PID: $($process.Id)）" -ForegroundColor Cyan
} else {
    Write-Host "   ❌ 前端启动失败" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  启动完成！" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📍 访问地址：" -ForegroundColor Yellow
Write-Host "   后端API:    http://localhost:8080/api （需手动启动）" -ForegroundColor White
Write-Host "   管理后台:   http://localhost:5172" -ForegroundColor White
Write-Host ""
Write-Host "💡 提示：" -ForegroundColor Yellow
Write-Host "   - Redis 服务已启动" -ForegroundColor White
Write-Host "   - 前端服务运行在新窗口中" -ForegroundColor White
Write-Host "   - 请手动启动后端服务" -ForegroundColor White
Write-Host "   - 关闭窗口即可停止对应服务" -ForegroundColor White
Write-Host ""

Read-Host "按 Enter 键退出"


