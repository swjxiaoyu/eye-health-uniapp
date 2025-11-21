# uniApp Android 打包脚本 (PowerShell)
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "uniApp Android 打包脚本" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Node.js
Write-Host "[1/4] 检查环境..." -ForegroundColor Yellow
try {
    $nodeVersion = node -v
    Write-Host "[✓] Node.js 版本: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "[错误] 未安装 Node.js，请先安装 Node.js 16+" -ForegroundColor Red
    exit 1
}

# 检查 Java
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "[✓] Java 已安装" -ForegroundColor Green
} catch {
    Write-Host "[警告] 未检测到 Java，APK 签名可能需要手动操作" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "[2/4] 安装依赖..." -ForegroundColor Yellow
npm install
if ($LASTEXITCODE -ne 0) {
    Write-Host "[错误] 依赖安装失败" -ForegroundColor Red
    exit 1
}
Write-Host "[✓] 依赖安装完成" -ForegroundColor Green

Write-Host ""
Write-Host "[3/4] 构建 Android App..." -ForegroundColor Yellow
npm run build:app-android
if ($LASTEXITCODE -ne 0) {
    Write-Host "[错误] 构建失败，请检查错误信息" -ForegroundColor Red
    exit 1
}
Write-Host "[✓] 构建完成" -ForegroundColor Green

Write-Host ""
Write-Host "[4/4] 构建结果" -ForegroundColor Yellow
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "APK 文件位置: unpackage\dist\build\app-android\" -ForegroundColor Cyan
Write-Host ""
Write-Host "注意: 生成的 APK 需要签名后才能安装到设备" -ForegroundColor Yellow
Write-Host "可以使用 sign-apk.bat 脚本进行签名" -ForegroundColor Yellow
Write-Host "====================================" -ForegroundColor Cyan



