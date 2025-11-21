# 清理 UniApp 项目脚本
# 编码：UTF-8

$ErrorActionPreference = "Continue"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  清理 UniApp 项目" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

$projectPath = Join-Path $PSScriptRoot "eye-health-platform-uniApp"

if (-not (Test-Path $projectPath)) {
    Write-Host "❌ 找不到项目目录: $projectPath" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

Set-Location $projectPath

# 1. 删除 node_modules
Write-Host "[1/4] 删除 node_modules..." -ForegroundColor Yellow
if (Test-Path "node_modules") {
    Write-Host "   正在删除 node_modules，这可能需要几分钟..." -ForegroundColor Gray
    Remove-Item -Recurse -Force "node_modules" -ErrorAction SilentlyContinue
    if (-not (Test-Path "node_modules")) {
        Write-Host "   ✅ node_modules 已删除" -ForegroundColor Green
    } else {
        Write-Host "   ⚠️  node_modules 删除失败，请手动删除" -ForegroundColor Yellow
    }
} else {
    Write-Host "   ℹ️  node_modules 不存在" -ForegroundColor Gray
}

# 2. 删除 package-lock.json
Write-Host ""
Write-Host "[2/4] 删除 package-lock.json..." -ForegroundColor Yellow
if (Test-Path "package-lock.json") {
    Remove-Item -Force "package-lock.json" -ErrorAction SilentlyContinue
    Write-Host "   ✅ package-lock.json 已删除" -ForegroundColor Green
} else {
    Write-Host "   ℹ️  package-lock.json 不存在" -ForegroundColor Gray
}

# 3. 清理 npm 缓存
Write-Host ""
Write-Host "[3/4] 清理 npm 缓存..." -ForegroundColor Yellow
try {
    npm cache clean --force 2>&1 | Out-Null
    Write-Host "   ✅ npm 缓存已清理" -ForegroundColor Green
} catch {
    Write-Host "   ⚠️  npm 缓存清理失败（可能未安装 npm）" -ForegroundColor Yellow
}

# 4. 删除编译产物
Write-Host ""
Write-Host "[4/4] 删除编译产物..." -ForegroundColor Yellow
if (Test-Path "unpackage\dist") {
    Remove-Item -Recurse -Force "unpackage\dist" -ErrorAction SilentlyContinue
    Write-Host "   ✅ 编译产物已删除" -ForegroundColor Green
} else {
    Write-Host "   ℹ️  编译产物不存在" -ForegroundColor Gray
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  清理完成！" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "  1. 运行 npm install 重新安装依赖" -ForegroundColor White
Write-Host "  2. 在 HBuilderX 中清理项目缓存（项目 → 清理 → 清理项目缓存）" -ForegroundColor White
Write-Host "  3. 重新编译项目" -ForegroundColor White
Write-Host ""
Read-Host "按 Enter 键退出"





