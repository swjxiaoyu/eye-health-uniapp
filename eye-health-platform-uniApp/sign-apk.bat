@echo off
chcp 65001 >nul
setlocal

set KEYSTORE=eye-health.keystore
set ALIAS=eye-health
set UNSIGNED_APK=unpackage\dist\build\app-android\app-release-unsigned.apk
set SIGNED_APK=unpackage\dist\build\app-android\app-release-signed.apk

echo ====================================
echo APK 签名脚本
echo ====================================
echo.

if not exist "%UNSIGNED_APK%" (
    echo [错误] 未找到 APK 文件
    echo 路径: %UNSIGNED_APK%
    echo.
    echo 请先运行 build-android.bat 构建 APK
    pause
    exit /b 1
)

if not exist "%KEYSTORE%" (
    echo [提示] 未找到密钥库文件，正在生成新的密钥库...
    echo.
    echo 请按照提示填写信息：
    echo - 密钥库密码：设置一个强密码（请记住！）
    echo - 密钥密码：可以与密钥库密码相同
    echo - 其他信息：按实际情况填写
    echo.
    keytool -genkey -v -keystore %KEYSTORE% -alias %ALIAS% -keyalg RSA -keysize 2048 -validity 10000
    if %errorlevel% neq 0 (
        echo [错误] 密钥库生成失败
        pause
        exit /b 1
    )
    echo.
    echo [✓] 密钥库生成成功
) else (
    echo [✓] 找到密钥库文件: %KEYSTORE%
)

echo.
echo [1/2] 正在签名 APK...
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %KEYSTORE% -signedjar %SIGNED_APK% %UNSIGNED_APK% %ALIAS%

if %errorlevel% neq 0 (
    echo [错误] 签名失败，请检查密钥库密码是否正确
    pause
    exit /b 1
)
echo [✓] 签名完成

echo.
echo [2/2] 正在验证签名...
jarsigner -verify -verbose -certs %SIGNED_APK% >nul 2>&1

if %errorlevel% neq 0 (
    echo [警告] 签名验证失败
) else (
    echo [✓] 签名验证通过
)

echo.
echo ====================================
echo 签名完成！
echo ====================================
echo 已签名的 APK: %SIGNED_APK%
echo.
echo 可以使用以下命令安装到设备：
echo adb install "%SIGNED_APK%"
echo ====================================
echo.

pause



