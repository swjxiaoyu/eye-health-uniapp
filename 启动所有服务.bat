@echo off
chcp 65001 >nul
echo ====================================
echo   眼健康平台 - 完整启动脚本
echo ====================================
echo.

REM 设置项目根目录
set PROJECT_ROOT=%~dp0
cd /d %PROJECT_ROOT%

REM 检查Docker是否运行
echo [1/6] 检查 Docker 并启动 Redis...
docker ps >nul 2>&1
if %errorlevel% neq 0 (
    echo    ❌ Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)
echo    ✅ Docker 运行正常

REM 启动 Redis
echo    检查 Redis 容器...
docker ps -a | findstr "eye-health-redis" >nul
if %errorlevel% neq 0 (
    echo    正在创建 Redis 容器...
    docker-compose -f docker-compose.yml up -d redis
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

REM 启动 AI Docker 服务
echo.
echo [2/6] 检查并启动 AI Docker 服务（MinIO、AI服务等）...
if exist "%PROJECT_ROOT%ai\docker-compose.yml" (
    echo    正在启动 AI Docker 服务...
    cd /d "%PROJECT_ROOT%ai"
    docker-compose up -d
    if %errorlevel% equ 0 (
        echo    ✅ AI Docker 服务已启动
    ) else (
        echo    ⚠️  AI Docker 服务启动失败（可能已运行或需要手动启动）
    )
    cd /d "%PROJECT_ROOT%"
) else (
    echo    ⚠️  未找到 AI Docker 配置文件，跳过
)

REM 检查 Java 环境
echo.
echo [3/6] 检查 Java 环境...
set JAVA_CHECK=1
call java -version >nul 2>&1
if errorlevel 1 (
    set JAVA_CHECK=1
    echo    ❌ 未检测到 Java，请安装 Java 17 或更高版本
    echo    💡 提示：后端服务需要 Java 17+
    echo    ⚠️  将继续执行，但后端服务可能无法启动
) else (
    set JAVA_CHECK=0
    echo    ✅ Java 环境正常
)

REM 检查 Maven 环境
echo.
echo [4/6] 检查 Maven 环境...
set MAVEN_CHECK=1
call mvn -version >nul 2>&1
if errorlevel 1 (
    set MAVEN_CHECK=1
    echo    ❌ 未检测到 Maven，请安装 Maven
    echo    💡 提示：后端服务需要 Maven 来构建和运行
    echo    ⚠️  将继续执行，但后端服务可能无法启动
) else (
    set MAVEN_CHECK=0
    echo    ✅ Maven 环境正常
)

REM 启动 Java 后端服务
echo.
echo [5/6] 启动 Java 后端服务...
if exist "%PROJECT_ROOT%eye-health-platform\eye-health-startup\pom.xml" (
    if %JAVA_CHECK% equ 0 (
        if %MAVEN_CHECK% equ 0 (
            echo    正在启动后端服务（端口: 8080）...
            echo    ⚠️  首次启动需要先构建项目，请稍候...
            start "眼健康平台-后端服务" cmd /k "cd /d "%PROJECT_ROOT%eye-health-platform" && mvn clean install -DskipTests && cd eye-health-startup && mvn spring-boot:run"
            echo    ✅ 后端服务启动中
            echo    ℹ️  后端服务运行在新窗口中
            echo    ⏳ 请等待后端服务启动完成（首次启动约1-2分钟，后续约30-60秒）
        ) else (
            echo    ⚠️  Maven 环境异常，跳过后端服务启动
            echo    💡 请先安装并配置 Maven
        )
    ) else (
        echo    ⚠️  Java 环境异常，跳过后端服务启动
        echo    💡 请先安装并配置 Java 17+
    )
) else (
    echo    ⚠️  未找到后端项目，跳过
)

REM 检查 Node.js 环境
echo.
echo [6/6] 检查 Node.js 环境并启动前端服务...
set NODE_CHECK=1
call node -v >nul 2>&1
if errorlevel 1 (
    set NODE_CHECK=1
    echo    ❌ 未检测到 Node.js，请安装 Node.js
    echo    💡 提示：前端服务需要 Node.js
    echo    ⚠️  将继续执行，但前端服务可能无法启动
) else (
    set NODE_CHECK=0
    echo    ✅ Node.js 环境正常
)

REM 启动 Web 前端服务
echo.
echo    启动 Web 前端服务...
if exist "%PROJECT_ROOT%eye-health-platform-web\package.json" (
    if %NODE_CHECK% equ 0 (
        REM 检查 node_modules 是否存在
        if not exist "%PROJECT_ROOT%eye-health-platform-web\node_modules" (
            echo    正在安装前端依赖（首次运行需要较长时间）...
            cd /d "%PROJECT_ROOT%eye-health-platform-web"
            call npm install
            if %errorlevel% neq 0 (
                echo    ❌ 前端依赖安装失败
                cd /d "%PROJECT_ROOT%"
                goto :skip_frontend
            )
            cd /d "%PROJECT_ROOT%"
        )
        
        echo    正在启动 Web 前端开发服务器...
        start "眼健康平台-Web前端" cmd /k "cd /d "%PROJECT_ROOT%eye-health-platform-web" && npm run dev"
        echo    ✅ Web 前端服务启动中
        echo    ℹ️  Web 前端服务运行在新窗口中
    ) else (
        echo    ⚠️  Node.js 环境异常，跳过前端服务启动
        echo    💡 请先安装并配置 Node.js
    )
) else (
    echo    ⚠️  未找到 Web 前端项目，跳过
)
:skip_frontend

REM AI Python 服务提示
echo.
echo    检查 AI Python 服务...
if exist "%PROJECT_ROOT%ai\ai_service\main.py" (
    echo    💡 AI 服务可通过 Docker 运行（已在上方启动）
    echo    💡 如需直接运行 Python 服务，请手动执行：
    echo       cd ai\ai_service ^&^& python main.py
)

echo.
echo ====================================
echo   启动完成！
echo ====================================
echo.
echo 📍 服务访问地址：
echo    Redis:        localhost:6379
echo    MinIO:        http://localhost:9000 (控制台: http://localhost:9001)
echo    AI服务:       http://localhost:8000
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
echo    - 确保端口未被占用（6379, 8000, 8080, 9000, 9001, 5173）
echo.
pause

