@echo off
chcp 65001 >nul
echo ====================================
echo   移动端前端 - 微信小程序启动脚本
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

echo [提示] 微信小程序启动需要使用 HBuilderX IDE
echo.
echo 📋 启动步骤：
echo.
echo 1. 安装 HBuilderX IDE
echo    - 下载地址: https://www.dcloud.io/hbuilderx.html
echo    - 安装 App 开发版或标准版
echo.
echo 2. 安装微信开发者工具
echo    - 下载地址: https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html
echo    - 安装并登录微信开发者工具
echo.
echo 3. 在 HBuilderX 中运行
echo    - 打开 HBuilderX
echo    - 导入项目: %UNIAPP_DIR%
echo    - 点击 运行 ^> 运行到小程序模拟器 ^> 微信开发者工具
echo    - 首次运行需要配置微信开发者工具路径
echo.
echo 4. 配置小程序 AppID（可选）
echo    - 在 manifest.json 中配置 mp-weixin 的 appid
echo    - 如需发布，需要注册微信小程序账号
echo.

REM 检查微信开发者工具是否安装
set WXTOOL_PATH=C:\Program Files (x86)\Tencent\微信web开发者工具\cli.bat
if exist "%WXTOOL_PATH%" (
    echo ✅ 检测到微信开发者工具 CLI
    echo.
    
    REM 检查依赖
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
    
    echo 💡 如果已配置 uni-app CLI，可以使用以下命令：
    echo    cd "%UNIAPP_DIR%"
    echo    uni -p mp-weixin
    echo.
) else (
    echo ⚠️  未检测到微信开发者工具
    echo    请先安装: https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html
    echo.
)

echo ====================================
echo   注意事项
echo ====================================
echo.
echo 1. 微信小程序开发必须使用 HBuilderX 或 uni-app CLI
echo 2. 确保微信开发者工具已启动并登录
echo 3. 在微信开发者工具中：设置 ^> 安全设置 ^> 服务端口 开启
echo 4. 确保后端服务已启动: http://localhost:8080/api
echo.
pause


