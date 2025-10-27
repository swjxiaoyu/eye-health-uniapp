@echo off
chcp 65001
echo ============================================
echo 创建区块链健康记录表
echo ============================================
echo.

REM 提示输入数据库信息
set /p DB_HOST="请输入数据库主机地址 (默认: localhost): "
if "%DB_HOST%"=="" set DB_HOST=localhost

set /p DB_PORT="请输入数据库端口 (默认: 3306): "
if "%DB_PORT%"=="" set DB_PORT=3306

set /p DB_NAME="请输入数据库名称 (默认: eye_health): "
if "%DB_NAME%"=="" set DB_NAME=eye_health

set /p DB_USER="请输入数据库用户名 (默认: root): "
if "%DB_USER%"=="" set DB_USER=root

set /p DB_PASS="请输入数据库密码: "

echo.
echo 开始执行SQL脚本...
echo.

REM 执行SQL文件
mysql -h%DB_HOST% -P%DB_PORT% -u%DB_USER% -p%DB_PASS% %DB_NAME% < 数据库更新-添加区块链健康记录表.sql

if %errorlevel%==0 (
    echo.
    echo ============================================
    echo ✅ 表创建成功！
    echo ============================================
    echo.
    echo 已创建以下表:
    echo   - blockchain_health_record (区块链健康记录表)
    echo   - blockchain_data_authorization (区块链数据授权表)
    echo.
    echo 提示: 表结构已更新到数据库设计文档
    echo.
) else (
    echo.
    echo ============================================
    echo ❌ 表创建失败！
    echo ============================================
    echo.
    echo 请检查:
    echo   1. 数据库连接信息是否正确
    echo   2. 数据库是否存在
    echo   3. 用户是否有足够的权限
    echo.
)

pause

