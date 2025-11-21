@echo off
chcp 65001 >nul
echo ====================================
echo   重新安装项目依赖
echo ====================================
echo.

cd /d "%~dp0eye-health-platform-uniApp"

if not exist "package.json" (
    echo ❌ 找不到 package.json，请检查项目路径
    pause
    exit /b 1
)

echo 正在安装依赖，这可能需要几分钟...
echo.

call npm install

if %errorlevel% equ 0 (
    echo.
    echo ====================================
    echo   ✅ 依赖安装成功！
    echo ====================================
) else (
    echo.
    echo ====================================
    echo   ❌ 依赖安装失败
    echo ====================================
    echo.
    echo 可能的解决方案：
    echo   1. 检查网络连接
    echo   2. 尝试使用国内镜像：npm config set registry https://registry.npmmirror.com
    echo   3. 检查 Node.js 版本（建议 16+ 或 18+）
    echo.
)

pause





