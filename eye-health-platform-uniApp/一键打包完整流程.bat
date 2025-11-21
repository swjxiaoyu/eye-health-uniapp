@echo off
chcp 65001 >nul
title uniApp Android 完整打包流程
color 0A

echo ========================================
echo   uniApp Android 完整打包流程
echo ========================================
echo.

:menu
echo 请选择操作：
echo.
echo [1] 使用 HBuilderX 云打包（推荐）
echo [2] 创建签名密钥库
echo [3] 签名已生成的 APK
echo [4] 查看打包指南
echo [5] 退出
echo.
set /p choice=请输入选项 (1-5): 

if "%choice%"=="1" goto cloud_build
if "%choice%"=="2" goto create_keystore
if "%choice%"=="3" goto sign_apk
if "%choice%"=="4" goto show_guide
if "%choice%"=="5" goto end
goto menu

:cloud_build
echo.
echo ========================================
echo   HBuilderX 云打包步骤
echo ========================================
echo.
echo 1. 打开 HBuilderX
echo 2. 确保项目 eye-health-platform-uniApp 已打开
echo 3. 点击菜单：发行 → 原生 App-云打包
echo 4. 选择 Android 平台
echo 5. 选择"测试包"（首次打包）或"正式包"
echo 6. 如果是首次，创建证书（或使用已有证书）
echo 7. 点击"打包"按钮
echo 8. 等待打包完成，下载 APK
echo.
echo 详细步骤请查看：使用HBuilderX离线打包指南.md
echo.
pause
goto menu

:create_keystore
echo.
echo ========================================
echo   创建签名密钥库
echo ========================================
echo.
if exist "eye-health.keystore" (
    echo [警告] 密钥库文件已存在！
    echo.
    set /p overwrite=是否覆盖？(Y/N): 
    if /i not "%overwrite%"=="Y" goto menu
    del /f "eye-health.keystore" >nul 2>&1
)
echo.
echo 正在创建签名密钥库...
echo.
echo 请按照提示填写以下信息：
echo - 密钥库密码：设置一个强密码（请记住！）
echo - 密钥密码：可以与密钥库密码相同
echo - 姓名：填写您的姓名或组织名称
echo - 组织单位：填写组织单位
echo - 组织：填写组织名称
echo - 城市：填写城市
echo - 省份：填写省份
echo - 国家代码：CN（中国）
echo.
keytool -genkey -v -keystore eye-health.keystore -alias eye-health -keyalg RSA -keysize 2048 -validity 10000

if %errorlevel% equ 0 (
    echo.
    echo [✓] 密钥库创建成功！
    echo 文件位置: %CD%\eye-health.keystore
    echo.
    echo [重要] 请妥善保管密钥库文件和密码！
    echo 丢失后将无法更新应用！
) else (
    echo.
    echo [错误] 密钥库创建失败
)
echo.
pause
goto menu

:sign_apk
echo.
echo ========================================
echo   APK 签名
echo ========================================
echo.
if not exist "eye-health.keystore" (
    echo [错误] 未找到密钥库文件 eye-health.keystore
    echo 请先选择选项 [2] 创建密钥库
    echo.
    pause
    goto menu
)

set UNSIGNED_APK=
set SIGNED_APK=

echo 请选择要签名的 APK 文件：
echo.
echo [1] unpackage\release\apk\ 目录下的最新 APK
echo [2] 手动指定 APK 文件路径
echo.
set /p apk_choice=请输入选项 (1-2): 

if "%apk_choice%"=="1" (
    for /f "delims=" %%i in ('dir /b /o-d "unpackage\release\apk\*.apk" 2^>nul') do (
        set UNSIGNED_APK=unpackage\release\apk\%%i
        goto found_apk
    )
    echo [错误] 未找到 APK 文件
    pause
    goto menu
    :found_apk
    for %%f in ("%UNSIGNED_APK%") do set SIGNED_APK=unpackage\release\apk\%%~nf-signed%%~xf
) else if "%apk_choice%"=="2" (
    set /p UNSIGNED_APK=请输入 APK 文件路径: 
    if not exist "%UNSIGNED_APK%" (
        echo [错误] 文件不存在
        pause
        goto menu
    )
    for %%f in ("%UNSIGNED_APK%") do set SIGNED_APK=%%~dpnf-signed%%~xf
) else (
    goto menu
)

echo.
echo 正在签名 APK...
echo 未签名文件: %UNSIGNED_APK%
echo 签名后文件: %SIGNED_APK%
echo.

jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore eye-health.keystore -signedjar "%SIGNED_APK%" "%UNSIGNED_APK%" eye-health

if %errorlevel% equ 0 (
    echo.
    echo [✓] APK 签名成功！
    echo.
    echo 正在验证签名...
    jarsigner -verify -verbose -certs "%SIGNED_APK%" >nul 2>&1
    if %errorlevel% equ 0 (
        echo [✓] 签名验证通过
    ) else (
        echo [警告] 签名验证失败
    )
    echo.
    echo 已签名的 APK: %SIGNED_APK%
) else (
    echo.
    echo [错误] APK 签名失败
    echo 请检查密钥库密码是否正确
)
echo.
pause
goto menu

:show_guide
echo.
echo ========================================
echo   打包指南
echo ========================================
echo.
echo 已创建的文档：
echo.
echo 1. 使用HBuilderX离线打包指南.md
echo 2. uniApp-CLI打包详细指南.md
echo 3. CLI打包问题解决方案.md
echo 4. 完整打包流程总结.md
echo 5. 快速开始-CLI打包.md
echo.
echo 请使用文本编辑器打开查看详细内容
echo.
pause
goto menu

:end
echo.
echo 感谢使用！
echo.
pause
exit



