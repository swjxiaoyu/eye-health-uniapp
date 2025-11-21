@echo off
chcp 65001 >nul
echo ====================================
echo   移动端前端 - H5启动脚本
echo ====================================
echo.

REM 设置项目根目录
set PROJECT_ROOT=%~dp0
set UNIAPP_DIR=%PROJECT_ROOT%eye-health-platform-uniApp

REM 检查uniApp目录
if not exist "%UNIAPP_DIR%" (
    echo ❌ 找不到 uniApp 项目目录
    echo    路径: %UNIAPP_DIR%
    pause
    exit /b 1
)

cd /d "%UNIAPP_DIR%"

echo [提示] uniApp 项目启动有两种方式：
echo.
echo 方式一：使用 HBuilderX IDE（推荐）
echo   - 下载安装 HBuilderX: https://www.dcloud.io/hbuilderx.html
echo   - 在 HBuilderX 中导入项目目录
echo   - 点击 运行 ^> 运行到浏览器 ^> Chrome
echo.
echo 方式二：使用 uni-app CLI（需要先安装依赖）
echo   正在检查依赖...
echo.

REM 检查node_modules
if not exist "node_modules" (
    echo ⚠️  未安装依赖，正在安装...
    call npm install
    if %errorlevel% neq 0 (
        echo ❌ 依赖安装失败
        pause
        exit /b 1
    )
    echo ✅ 依赖安装完成
    echo.
)

REM 检查是否有uni命令或HBuilderX CLI
where uni >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ 检测到 uni-app CLI
    echo    正在启动 H5 开发服务器...
    echo.
    start "移动端-H5开发服务器" cmd /k "uni"
    echo ✅ H5 开发服务器已启动
    echo    请在浏览器中打开显示的地址
) else (
    echo ⚠️  未检测到 uni-app CLI
    echo.
    echo 请选择以下方式之一启动：
    echo.
    echo 1. 使用 HBuilderX IDE（推荐）：
    echo    - 下载: https://www.dcloud.io/hbuilderx.html
    echo    - 导入项目: %UNIAPP_DIR%
    echo    - 运行到浏览器: 运行 ^> 运行到浏览器
    echo.
    echo 2. 安装 uni-app CLI：
    echo    npm install -g @dcloudio/uvm
    echo    uvm
    echo.
    echo 3. 如果已安装 HBuilderX，可以使用其 CLI：
    echo    找到 HBuilderX 安装目录下的 cli.exe
    echo.
)

echo.
echo ====================================
echo   提示
echo ====================================
echo.
echo 📍 访问地址：通常是 http://localhost:8080（H5）
echo 💡 确保后端服务已启动: http://localhost:8080/api
echo.
pause


