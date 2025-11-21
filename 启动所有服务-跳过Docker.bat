@echo off
chcp 65001 >nul
echo ====================================
echo   眼健康平台 - 启动脚本（跳过Docker）
echo ====================================
echo.

REM 设置项目根目录
set PROJECT_ROOT=%~dp0
cd /d %PROJECT_ROOT%

REM 检查Docker是否运行（仅用于Redis）
echo [1/5] 检查 Docker 并启动 Redis...
docker ps >nul 2>&1
if %errorlevel% equ 0 (
    echo    ✅ Docker 运行正常
    echo    检查 Redis 容器...
    docker ps -a | findstr "eye-health-redis" >nul
    if %errorlevel% neq 0 (
        echo    正在创建 Redis 容器...
        docker-compose -f docker-compose.yml up -d redis
        if %errorlevel% equ 0 (
            echo    ✅ Redis 容器已创建
        ) else (
            echo    ⚠️  Redis 容器创建失败，将跳过
        )
    ) else (
        docker ps | findstr "eye-health-redis" >nul
        if %errorlevel% neq 0 (
            echo    正在启动 Redis 容器...
            docker start eye-health-redis
            if %errorlevel% equ 0 (
                echo    ✅ Redis 容器已启动
            ) else (
                echo    ⚠️  Redis 容器启动失败，将跳过
            )
        ) else (
            echo    ✅ Redis 容器运行中
        )
    )
) else (
    echo    ⚠️  Docker 未运行，将跳过 Redis 服务
    echo    💡 提示：如需使用 Redis，请先启动 Docker Desktop
)

REM 检查 Java 环境
echo.
echo [2/5] 检查 Java 环境...
java -version >nul 2>&1
if %errorlevel% equ 0 (
    echo    ✅ Java 环境正常
) else (
    echo    ❌ 未检测到 Java，请安装 Java 17 或更高版本
    echo    💡 提示：后端服务需要 Java 17+
    pause
    exit /b 1
)

REM 检查 Maven 环境
echo.
echo [3/5] 检查 Maven 环境...
mvn -version >nul 2>&1
if %errorlevel% equ 0 (
    echo    ✅ Maven 环境正常
) else (
    echo    ❌ 未检测到 Maven，请安装 Maven
    echo    💡 提示：后端服务需要 Maven 来构建和运行
    pause
    exit /b 1
)

REM 启动 Java 后端服务
echo.
echo [4/5] 启动 Java 后端服务...
if exist "%PROJECT_ROOT%eye-health-platform\eye-health-startup\pom.xml" (
    echo    正在启动后端服务（端口: 8080）...
    start "眼健康平台-后端服务" cmd /k "cd /d "%PROJECT_ROOT%eye-health-platform\eye-health-startup" && mvn spring-boot:run"
    echo    ✅ 后端服务启动中
    echo    ℹ️  后端服务运行在新窗口中
    echo    ⏳ 请等待后端服务启动完成（约30-60秒）
) else (
    echo    ❌ 未找到后端项目
    pause
    exit /b 1
)

REM 检查 Node.js 环境
echo.
echo [5/5] 检查 Node.js 环境并启动前端服务...
node -v >nul 2>&1
if %errorlevel% equ 0 (
    echo    ✅ Node.js 环境正常
) else (
    echo    ❌ 未检测到 Node.js，请安装 Node.js
    echo    💡 提示：前端服务需要 Node.js
    pause
    exit /b 1
)

REM 启动 Web 前端服务
echo.
echo    启动 Web 前端服务...
if exist "%PROJECT_ROOT%eye-health-platform-web\package.json" (
    REM 检查 node_modules 是否存在
    if not exist "%PROJECT_ROOT%eye-health-platform-web\node_modules" (
        echo    正在安装前端依赖（首次运行需要较长时间）...
        cd /d "%PROJECT_ROOT%eye-health-platform-web"
        call npm install
        if %errorlevel% neq 0 (
            echo    ❌ 前端依赖安装失败
            pause
            exit /b 1
        )
        cd /d "%PROJECT_ROOT%"
    )
    
    echo    正在启动 Web 前端开发服务器...
    start "眼健康平台-Web前端" cmd /k "cd /d "%PROJECT_ROOT%eye-health-platform-web" && npm run dev"
    echo    ✅ Web 前端服务启动中
    echo    ℹ️  Web 前端服务运行在新窗口中
) else (
    echo    ⚠️  未找到 Web 前端项目，跳过
)

REM AI Python 服务提示
echo.
echo    关于 AI 服务：
if exist "%PROJECT_ROOT%ai\ai_service\main.py" (
    echo    💡 AI 服务可以手动启动（如果需要）：
    echo       cd ai\ai_service
    echo       python -m pip install -r requirements.txt
    echo       python main.py
    echo    或者配置 Docker 镜像加速器后使用 Docker 启动
)

echo.
echo ====================================
echo   启动完成！
echo ====================================
echo.
echo 📍 服务访问地址：
echo    Redis:        localhost:6379 （如果已启动）
echo    后端API:      http://localhost:8080/api
echo    Web前端:      http://localhost:5173 (Vite默认端口)
echo.
echo 💡 提示：
echo    - 所有服务都在新窗口中运行
echo    - 关闭对应窗口即可停止对应服务
echo    - 确保 MySQL 数据库已启动（端口: 3306）
echo    - 数据库配置: localhost:3306/eye_health_platform
echo    - 默认账号: root/root
echo.
echo 📝 注意事项：
echo    - 首次启动可能需要较长时间（下载依赖、构建项目）
echo    - 如果服务启动失败，请检查对应窗口的错误信息
echo    - 确保端口未被占用（6379, 8080, 5173）
echo.
pause

