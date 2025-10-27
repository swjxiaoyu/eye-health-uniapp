@echo off
chcp 65001
echo ============================================
echo 数据库更新脚本 - 添加钱包登录字段
echo ============================================
echo.

echo 请确保MySQL服务已启动
echo 请确保已经创建了 eye_health 数据库
echo.

pause

echo 正在执行SQL更新...
echo.

mysql -u root -p eye_health < "数据库更新-添加钱包登录字段.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo ✅ 数据库更新成功！
    echo ============================================
    echo.
    echo 新增字段：
    echo   1. wallet_address - 钱包地址
    echo   2. login_type - 登录类型
    echo.
    echo 新增索引：
    echo   1. idx_wallet_address
    echo   2. idx_login_type
    echo.
) else (
    echo.
    echo ============================================
    echo ❌ 数据库更新失败！
    echo ============================================
    echo.
    echo 请检查：
    echo   1. MySQL服务是否启动
    echo   2. eye_health数据库是否存在
    echo   3. root用户密码是否正确
    echo.
)

pause

