# 重新安装项目依赖脚本
# 编码：UTF-8

$ErrorActionPreference = "Continue"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  重新安装项目依赖" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

$projectPath = Join-Path $PSScriptRoot "eye-health-platform-uniApp"

if (-not (Test-Path (Join-Path $projectPath "package.json"))) {
    Write-Host "❌ 找不到 package.json，请检查项目路径" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

Set-Location $projectPath

Write-Host "正在安装依赖，这可能需要几分钟..." -ForegroundColor Yellow
Write-Host ""

try {
    npm install
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "====================================" -ForegroundColor Cyan
        Write-Host "   ✅ 依赖安装成功！" -ForegroundColor Green
        Write-Host "====================================" -ForegroundColor Cyan
    } else {
        Write-Host ""
        Write-Host "====================================" -ForegroundColor Cyan
        Write-Host "   ❌ 依赖安装失败" -ForegroundColor Red
        Write-Host "====================================" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "可能的解决方案：" -ForegroundColor Yellow
        Write-Host "  1. 检查网络连接" -ForegroundColor White
        Write-Host "  2. 尝试使用国内镜像：" -ForegroundColor White
        Write-Host "     npm config set registry https://registry.npmmirror.com" -ForegroundColor Gray
        Write-Host "  3. 检查 Node.js 版本（建议 16+ 或 18+）" -ForegroundColor White
        Write-Host ""
    }
} catch {
    Write-Host ""
    Write-Host "❌ 安装过程中出现错误: $_" -ForegroundColor Red
}

Write-Host ""
Read-Host "按 Enter 键退出"





