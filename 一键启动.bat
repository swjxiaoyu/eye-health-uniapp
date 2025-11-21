@echo off
chcp 65001 >nul
echo ====================================
echo   眼健康平台 - 一键启动脚本
echo ====================================
echo.

REM 设置项目根目录
set PROJECT_ROOT=%~dp0
cd /d %PROJECT_ROOT%

REM 检查Docker是否运行
echo [1/2] 检查 Docker 并启动 Redis...
docker ps >nul 2>&1
if %errorlevel% neq 0 (
    echo    ❌ Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)
echo    ✅ Docker 运行正常

REM 检查并启动 Redis
echo    检查 Redis 容器...
docker ps -a | findstr "eye-health-redis" >nul
if %errorlevel% neq 0 (
    echo    正在创建 Redis 容器...
    docker run -d -p 6379:6379 --name eye-health-redis redis:7-alpine
    if %errorlevel% neq 0 (
        echo    ❌ Redis 容器启动失败
        pause
        exit /b 1
    )
    echo    ✅ Redis 容器已创建
) else (
    docker ps | findstr "eye-health-redis" >nul
    if %errorlevel% neq 0 (
        echo    正在启动 Redis 容器...
        docker start eye-health-redis
        if %errorlevel% neq 0 (
            echo    ❌ Redis 容器启动失败
            pause
            exit /b 1
        )
        echo    ✅ Redis 容器已启动
    ) else (
        echo    ✅ Redis 容器运行中
    )
)

REM 启动前端管理后台
echo.
echo [2/2] 启动前端管理后台...
cd %PROJECT_ROOT%eye-health-platform-admin
if not exist "package.json" (
    echo    ❌ 找不到 package.json，请检查项目路径
    pause
    exit /b 1
)

REM 在新窗口中启动前端
echo    正在启动前端开发服务器...
start "眼健康平台-前端管理后台" cmd /k "cd /d "%PROJECT_ROOT%eye-health-platform-admin" && npm run dev"

echo    ✅ 前端管理后台启动中（端口: 5172）
echo    ℹ️  前端服务运行在新窗口中
echo.

echo ====================================
echo   启动完成！
echo ====================================
echo.
echo 📍 访问地址：
echo    后端API:    http://localhost:8080/api （需手动启动）
echo    管理后台:   http://localhost:5172
echo.
echo 💡 提示：
echo    - Redis 服务已启动
echo    - 前端服务运行在新窗口中
echo    - 请手动启动后端服务
echo    - 关闭窗口即可停止对应服务
echo.
pause

