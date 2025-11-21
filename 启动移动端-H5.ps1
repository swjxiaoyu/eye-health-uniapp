# 移动端前端 - H5启动脚本 (PowerShell)
# 编码：UTF-8

$ErrorActionPreference = "Continue"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  移动端前端 - H5启动脚本" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
$UNIAPP_DIR = Join-Path $PROJECT_ROOT "eye-health-platform-uniApp"

# 检查uniApp目录
if (-not (Test-Path $UNIAPP_DIR)) {
    Write-Host "❌ 找不到 uniApp 项目目录" -ForegroundColor Red
    Write-Host "   路径: $UNIAPP_DIR" -ForegroundColor Yellow
    Read-Host "按 Enter 键退出"
    exit 1
}

Set-Location $UNIAPP_DIR

Write-Host "[提示] uniApp 项目启动有两种方式：" -ForegroundColor Yellow
Write-Host ""
Write-Host "方式一：使用 HBuilderX IDE（推荐）" -ForegroundColor Green
Write-Host "  - 下载安装 HBuilderX: https://www.dcloud.io/hbuilderx.html" -ForegroundColor White
Write-Host "  - 在 HBuilderX 中导入项目目录" -ForegroundColor White
Write-Host "  - 点击 运行 > 运行到浏览器 > Chrome" -ForegroundColor White
Write-Host ""
Write-Host "方式二：使用 uni-app CLI（需要先安装依赖）" -ForegroundColor Green
Write-Host "   正在检查依赖..." -ForegroundColor Gray
Write-Host ""

# 检查node_modules
if (-not (Test-Path "node_modules")) {
    Write-Host "⚠️  未安装依赖，正在安装..." -ForegroundColor Yellow
    npm install
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ 依赖安装失败" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
    Write-Host "✅ 依赖安装完成" -ForegroundColor Green
    Write-Host ""
}

# 检查是否有uni命令
$uniCmd = Get-Command uni -ErrorAction SilentlyContinue
if ($uniCmd) {
    Write-Host "✅ 检测到 uni-app CLI" -ForegroundColor Green
    Write-Host "   正在启动 H5 开发服务器..." -ForegroundColor Gray
    Write-Host ""
    
    Start-Process -FilePath "powershell.exe" `
        -ArgumentList "-NoExit", "-Command", "cd '$UNIAPP_DIR'; uni" `
        -WindowStyle Normal
    
    Write-Host "✅ H5 开发服务器已启动" -ForegroundColor Green
    Write-Host "   请在浏览器中打开显示的地址" -ForegroundColor Cyan
} else {
    Write-Host "⚠️  未检测到 uni-app CLI" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "请选择以下方式之一启动：" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "1. 使用 HBuilderX IDE（推荐）：" -ForegroundColor Green
    Write-Host "   - 下载: https://www.dcloud.io/hbuilderx.html" -ForegroundColor White
    Write-Host "   - 导入项目: $UNIAPP_DIR" -ForegroundColor White
    Write-Host "   - 运行到浏览器: 运行 > 运行到浏览器" -ForegroundColor White
    Write-Host ""
    Write-Host "2. 安装 uni-app CLI：" -ForegroundColor Green
    Write-Host "   npm install -g @dcloudio/uvm" -ForegroundColor White
    Write-Host "   uvm" -ForegroundColor White
    Write-Host ""
    Write-Host "3. 如果已安装 HBuilderX，可以使用其 CLI：" -ForegroundColor Green
    Write-Host "   找到 HBuilderX 安装目录下的 cli.exe" -ForegroundColor White
    Write-Host ""
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  提示" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📍 访问地址：通常是 http://localhost:8080（H5）" -ForegroundColor Yellow
Write-Host "💡 确保后端服务已启动: http://localhost:8080/api" -ForegroundColor Yellow
Write-Host ""

Read-Host "按 Enter 键退出"


