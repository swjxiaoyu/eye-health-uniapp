# 眼健康平台 - 完整启动脚本 (PowerShell)
# 编码：UTF-8
# 功能：启动所有服务（Redis、后端、前端、AI服务等）

# 设置错误处理：遇到错误时继续执行，不停止脚本
$ErrorActionPreference = "Continue"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  眼健康平台 - 完整启动脚本" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $PROJECT_ROOT

# 检查Docker是否运行
Write-Host "[1/6] 检查 Docker 并启动 Redis..." -ForegroundColor Yellow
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

# 启动 Redis
Write-Host "   检查 Redis 容器..." -ForegroundColor Gray
$redisExists = docker ps -a 2>&1 | Select-String "eye-health-redis"
$redisRunning = docker ps 2>&1 | Select-String "eye-health-redis"

if (-not $redisExists) {
    Write-Host "   正在创建 Redis 容器..." -ForegroundColor Yellow
    docker-compose -f docker-compose.yml up -d redis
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

# 检查并启动 AI Docker 服务（可选）
Write-Host ""
Write-Host "[2/6] 检查并启动 AI Docker 服务（MinIO、AI服务等）..." -ForegroundColor Yellow
$aiDockerPath = Join-Path $PROJECT_ROOT "ai\docker-compose.yml"
if (Test-Path $aiDockerPath) {
    Write-Host "   正在启动 AI Docker 服务..." -ForegroundColor Gray
    Set-Location (Join-Path $PROJECT_ROOT "ai")
    docker-compose up -d
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   ✅ AI Docker 服务已启动" -ForegroundColor Green
    } else {
        Write-Host "   ⚠️  AI Docker 服务启动失败（可能已运行或需要手动启动）" -ForegroundColor Yellow
    }
    Set-Location $PROJECT_ROOT
} else {
    Write-Host "   ⚠️  未找到 AI Docker 配置文件，跳过" -ForegroundColor Yellow
}

# 检查 Java 环境
Write-Host ""
Write-Host "[3/6] 检查 Java 环境..." -ForegroundColor Yellow
try {
    $javaOutput = java -version 2>&1
    $javaVersion = $javaOutput | Select-String "version"
    if ($javaVersion) {
        Write-Host "   ✅ Java 环境正常: $javaVersion" -ForegroundColor Green
    } else {
        Write-Host "   ❌ 未检测到 Java，请安装 Java 17 或更高版本" -ForegroundColor Red
        Write-Host "   💡 提示：后端服务需要 Java 17+" -ForegroundColor Yellow
    }
} catch {
    Write-Host "   ❌ 未检测到 Java，请安装 Java 17 或更高版本" -ForegroundColor Red
    Write-Host "   💡 提示：后端服务需要 Java 17+" -ForegroundColor Yellow
}

# 检查 Maven 环境
Write-Host ""
Write-Host "[4/6] 检查 Maven 环境..." -ForegroundColor Yellow
try {
    $mvnOutput = mvn -version 2>&1
    $mvnVersion = $mvnOutput | Select-String "Apache Maven"
    if ($mvnVersion) {
        Write-Host "   ✅ Maven 环境正常" -ForegroundColor Green
    } else {
        Write-Host "   ❌ 未检测到 Maven，请安装 Maven" -ForegroundColor Red
        Write-Host "   💡 提示：后端服务需要 Maven 来构建和运行" -ForegroundColor Yellow
    }
} catch {
    Write-Host "   ❌ 未检测到 Maven，请安装 Maven" -ForegroundColor Red
    Write-Host "   💡 提示：后端服务需要 Maven 来构建和运行" -ForegroundColor Yellow
}

# 启动 Java 后端服务
Write-Host ""
Write-Host "[5/6] 启动 Java 后端服务..." -ForegroundColor Yellow
$backendPath = Join-Path $PROJECT_ROOT "eye-health-platform\eye-health-startup"
if (Test-Path (Join-Path $backendPath "pom.xml")) {
    Write-Host "   正在启动后端服务（端口: 8080）..." -ForegroundColor Gray
    $backendProcess = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c", "cd /d `"$backendPath`" && mvn spring-boot:run" `
        -WindowStyle Normal `
        -PassThru `
        -WorkingDirectory $backendPath
    
    if ($backendProcess) {
        Write-Host "   ✅ 后端服务启动中（PID: $($backendProcess.Id)）" -ForegroundColor Green
        Write-Host "   ℹ️  后端服务运行在新窗口中" -ForegroundColor Cyan
    } else {
        Write-Host "   ❌ 后端服务启动失败" -ForegroundColor Red
    }
} else {
    Write-Host "   ⚠️  未找到后端项目，跳过" -ForegroundColor Yellow
}

# 检查 Node.js 环境
Write-Host ""
Write-Host "[6/6] 检查 Node.js 环境并启动前端服务..." -ForegroundColor Yellow
try {
    $nodeVersion = node -v 2>&1
    if ($nodeVersion) {
        Write-Host "   ✅ Node.js 环境正常: $nodeVersion" -ForegroundColor Green
    } else {
        Write-Host "   ❌ 未检测到 Node.js，请安装 Node.js" -ForegroundColor Red
        Write-Host "   💡 提示：前端服务需要 Node.js" -ForegroundColor Yellow
    }
} catch {
    Write-Host "   ❌ 未检测到 Node.js，请安装 Node.js" -ForegroundColor Red
    Write-Host "   💡 提示：前端服务需要 Node.js" -ForegroundColor Yellow
}

# 启动 Web 前端服务
Write-Host ""
Write-Host "   启动 Web 前端服务..." -ForegroundColor Gray
$webFrontendPath = Join-Path $PROJECT_ROOT "eye-health-platform-web"
if (Test-Path (Join-Path $webFrontendPath "package.json")) {
    # 检查 node_modules 是否存在
    if (-not (Test-Path (Join-Path $webFrontendPath "node_modules"))) {
        Write-Host "   正在安装前端依赖..." -ForegroundColor Yellow
        Set-Location $webFrontendPath
        npm install
        Set-Location $PROJECT_ROOT
    }
    
    Write-Host "   正在启动 Web 前端开发服务器..." -ForegroundColor Gray
    $webFrontendProcess = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c", "cd /d `"$webFrontendPath`" && npm run dev" `
        -WindowStyle Normal `
        -PassThru `
        -WorkingDirectory $webFrontendPath
    
    if ($webFrontendProcess) {
        Write-Host "   ✅ Web 前端服务启动中（PID: $($webFrontendProcess.Id)）" -ForegroundColor Green
        Write-Host "   ℹ️  Web 前端服务运行在新窗口中" -ForegroundColor Cyan
    } else {
        Write-Host "   ❌ Web 前端服务启动失败" -ForegroundColor Red
    }
} else {
    Write-Host "   ⚠️  未找到 Web 前端项目，跳过" -ForegroundColor Yellow
}

# 启动 AI Python 服务（可选，如果不用Docker）
Write-Host ""
Write-Host "   检查 AI Python 服务..." -ForegroundColor Gray
$aiServicePath = Join-Path $PROJECT_ROOT "ai\ai_service"
if (Test-Path (Join-Path $aiServicePath "main.py")) {
    Write-Host "   💡 AI 服务可通过 Docker 运行（已在上方启动）" -ForegroundColor Cyan
    Write-Host "   💡 如需直接运行 Python 服务，请手动执行：" -ForegroundColor Cyan
    Write-Host "      cd ai\ai_service && python main.py" -ForegroundColor Gray
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  启动完成！" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📍 服务访问地址：" -ForegroundColor Yellow
Write-Host "   Redis:        localhost:6379" -ForegroundColor White
Write-Host "   MinIO:        http://localhost:9000 (控制台: http://localhost:9001)" -ForegroundColor White
Write-Host "   AI服务:       http://localhost:8000" -ForegroundColor White
Write-Host "   后端API:      http://localhost:8080/api" -ForegroundColor White
Write-Host "   Web前端:      http://localhost:5173 (Vite默认端口)" -ForegroundColor White
Write-Host ""
Write-Host "💡 提示：" -ForegroundColor Yellow
Write-Host "   - 所有服务都在新窗口中运行" -ForegroundColor White
Write-Host "   - 关闭对应窗口即可停止对应服务" -ForegroundColor White
Write-Host "   - 确保 MySQL 数据库已启动（端口: 3306）" -ForegroundColor White
Write-Host "   - 数据库配置: localhost:3306/eye_health_platform" -ForegroundColor White
Write-Host "   - 默认账号: root/root" -ForegroundColor White
Write-Host ""
Write-Host "📝 注意事项：" -ForegroundColor Yellow
Write-Host "   - 首次启动可能需要较长时间（下载依赖、构建项目）" -ForegroundColor White
Write-Host "   - 如果服务启动失败，请检查对应窗口的错误信息" -ForegroundColor White
Write-Host "   - 确保端口未被占用（6379, 8000, 8080, 9000, 9001, 5173）" -ForegroundColor White
Write-Host ""

Read-Host "按 Enter 键退出"

