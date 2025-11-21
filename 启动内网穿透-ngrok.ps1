# 内网穿透启动脚本 (ngrok) - PowerShell 版本
# 编码：UTF-8

$ErrorActionPreference = "Continue"

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "  内网穿透启动脚本 (ngrok)" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 检查 ngrok 是否安装
try {
    $ngrokPath = Get-Command ngrok -ErrorAction Stop
    Write-Host "✅ 找到 ngrok: $($ngrokPath.Source)" -ForegroundColor Green
} catch {
    Write-Host "❌ 未找到 ngrok，请先安装：" -ForegroundColor Red
    Write-Host "   1. 访问 https://ngrok.com/download" -ForegroundColor Yellow
    Write-Host "   2. 下载并解压 ngrok.exe" -ForegroundColor Yellow
    Write-Host "   3. 将 ngrok.exe 添加到系统 PATH，或放在当前目录" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""

# 检查是否已配置 authtoken
Write-Host "检查 ngrok 配置..." -ForegroundColor Yellow
try {
    ngrok config check 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "⚠️  未检测到 ngrok authtoken" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "请先配置 authtoken：" -ForegroundColor Yellow
        Write-Host "  1. 访问 https://dashboard.ngrok.com/get-started/your-authtoken" -ForegroundColor Cyan
        Write-Host "  2. 复制 authtoken" -ForegroundColor Cyan
        Write-Host "  3. 运行命令：ngrok config add-authtoken YOUR_TOKEN" -ForegroundColor Cyan
        Write-Host ""
        $authtoken = Read-Host "请输入 authtoken（或按 Enter 跳过）"
        if ($authtoken) {
            ngrok config add-authtoken $authtoken
            if ($LASTEXITCODE -eq 0) {
                Write-Host "✅ authtoken 配置成功" -ForegroundColor Green
            } else {
                Write-Host "❌ authtoken 配置失败" -ForegroundColor Red
                Read-Host "按 Enter 键退出"
                exit 1
            }
        }
    }
} catch {
    Write-Host "⚠️  无法检查 ngrok 配置，继续执行..." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "正在启动 ngrok（映射本地 8080 端口）..." -ForegroundColor Yellow
Write-Host ""
Write-Host "📝 提示：" -ForegroundColor Cyan
Write-Host "   - ngrok 启动后会显示公网 URL" -ForegroundColor White
Write-Host "   - 复制这个 URL，格式类似：https://xxxx.ngrok-free.app" -ForegroundColor White
Write-Host "   - 在 App 的 API 配置页面中设置：https://xxxx.ngrok-free.app/api" -ForegroundColor White
Write-Host "   - 按 Ctrl+C 停止 ngrok" -ForegroundColor White
Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 启动 ngrok
ngrok http 8080





