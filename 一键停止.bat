@echo off
chcp 65001 >nul
echo ====================================
echo   眼健康平台 - 一键停止脚本
echo ====================================
echo.

REM 停止 Redis 容器
echo [1/2] 停止 Redis 容器...
docker ps | findstr "eye-health-redis" >nul
if %errorlevel% eq 0 (
    docker stop eye-health-redis >nul 2>&1
    echo    ✅ Redis 容器已停止
) else (
    echo    ℹ️  Redis 容器未运行
)

REM 停止后端和前端进程（通过窗口标题查找）
echo.
echo [2/2] 停止后端和前端服务...
taskkill /FI "WINDOWTITLE eq 眼健康平台-后端服务*" /T /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq 眼健康平台-前端管理后台*" /T /F >nul 2>&1

REM 也可以尝试通过进程名停止
taskkill /F /IM java.exe /FI "WINDOWTITLE eq *眼健康平台*" >nul 2>&1
taskkill /F /IM node.exe /FI "WINDOWTITLE eq *眼健康平台*" >nul 2>&1

echo    ✅ 后端和前端服务已停止
echo.

echo ====================================
echo   停止完成！
echo ====================================
echo.
pause


