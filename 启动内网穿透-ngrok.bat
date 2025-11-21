@echo off
chcp 65001 >nul
echo ====================================
echo   内网穿透启动脚本 (ngrok)
echo ====================================
echo.

REM 检查 ngrok 是否安装
where ngrok >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 未找到 ngrok，请先安装：
    echo    1. 访问 https://ngrok.com/download
    echo    2. 下载并解压 ngrok.exe
    echo    3. 将 ngrok.exe 添加到系统 PATH，或放在当前目录
    echo.
    pause
    exit /b 1
)

echo ✅ 找到 ngrok
echo.

REM 检查是否已配置 authtoken
echo 检查 ngrok 配置...
ngrok config check >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  未检测到 ngrok authtoken
    echo.
    echo 请先配置 authtoken：
    echo   1. 访问 https://dashboard.ngrok.com/get-started/your-authtoken
    echo   2. 复制 authtoken
    echo   3. 运行命令：ngrok config add-authtoken YOUR_TOKEN
    echo.
    set /p authtoken="请输入 authtoken（或按 Enter 跳过）: "
    if not "!authtoken!"=="" (
        ngrok config add-authtoken !authtoken!
        if %errorlevel% equ 0 (
            echo ✅ authtoken 配置成功
        ) else (
            echo ❌ authtoken 配置失败
            pause
            exit /b 1
        )
    )
)

echo.
echo 正在启动 ngrok（映射本地 8080 端口）...
echo.
echo 📝 提示：
echo    - ngrok 启动后会显示公网 URL
echo    - 复制这个 URL，格式类似：https://xxxx.ngrok-free.app
echo    - 在 App 的 API 配置页面中设置：https://xxxx.ngrok-free.app/api
echo    - 按 Ctrl+C 停止 ngrok
echo.
echo ====================================
echo.

REM 启动 ngrok
ngrok http 8080

pause





