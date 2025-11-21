@echo off
chcp 65001 >nul
echo ====================================
echo uniApp Android 打包脚本
echo ====================================
echo.

echo [1/4] 检查环境...
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未安装 Node.js，请先安装 Node.js 16+
    pause
    exit /b 1
)
echo [✓] Node.js 已安装

java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 未检测到 Java，APK 签名可能需要手动操作
) else (
    echo [✓] Java 已安装
)

echo.
echo [2/4] 安装依赖...
call npm install
if %errorlevel% neq 0 (
    echo [错误] 依赖安装失败
    pause
    exit /b 1
)
echo [✓] 依赖安装完成

echo.
echo [3/4] 构建 Android App...
call npm run build:app-android
if %errorlevel% neq 0 (
    echo [错误] 构建失败，请检查错误信息
    pause
    exit /b 1
)
echo [✓] 构建完成

echo.
echo [4/4] 构建结果
echo ====================================
echo APK 文件位置: unpackage\dist\build\app-android\
echo.
echo 注意: 生成的 APK 需要签名后才能安装到设备
echo 可以使用 sign-apk.bat 脚本进行签名
echo ====================================
echo.

pause



