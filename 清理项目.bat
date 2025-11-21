@echo off
chcp 65001 >nul
echo ====================================
echo   清理 UniApp 项目
echo ====================================
echo.

cd /d "%~dp0eye-health-platform-uniApp"

echo [1/4] 删除 node_modules...
if exist "node_modules" (
    echo    正在删除 node_modules，这可能需要几分钟...
    rmdir /s /q "node_modules"
    echo    ✅ node_modules 已删除
) else (
    echo    ℹ️  node_modules 不存在
)

echo.
echo [2/4] 删除 package-lock.json...
if exist "package-lock.json" (
    del /q "package-lock.json"
    echo    ✅ package-lock.json 已删除
) else (
    echo    ℹ️  package-lock.json 不存在
)

echo.
echo [3/4] 清理 npm 缓存...
call npm cache clean --force
if %errorlevel% equ 0 (
    echo    ✅ npm 缓存已清理
) else (
    echo    ⚠️  npm 缓存清理失败（可能未安装 npm）
)

echo.
echo [4/4] 删除编译产物...
if exist "unpackage\dist" (
    rmdir /s /q "unpackage\dist"
    echo    ✅ 编译产物已删除
) else (
    echo    ℹ️  编译产物不存在
)

echo.
echo ====================================
echo   清理完成！
echo ====================================
echo.
echo 下一步操作：
echo   1. 运行 npm install 重新安装依赖
echo   2. 在 HBuilderX 中清理项目缓存
echo   3. 重新编译项目
echo.
pause





