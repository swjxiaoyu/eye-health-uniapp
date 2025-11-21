# uniApp CLI 命令行打包详细指南

## 📋 前置要求

### 1. 安装 Node.js
- 版本要求：Node.js 16+ 
- 下载地址：https://nodejs.org/
- 验证安装：
```bash
node -v
npm -v
```

### 2. 安装 uniApp CLI
```bash
# 全局安装 uniApp CLI
npm install -g @dcloudio/uvm
uvm
npm install -g @dcloudio/cli

# 验证安装
uni -v
```

### 3. 安装 Android 开发环境（必需）

#### 3.1 安装 JDK
- 版本要求：JDK 8 或 JDK 11
- 下载地址：https://www.oracle.com/java/technologies/downloads/
- 或者使用 OpenJDK：https://adoptium.net/

**配置环境变量：**
```bash
# Windows
JAVA_HOME=C:\Program Files\Java\jdk-11
PATH=%JAVA_HOME%\bin;%PATH%

# 验证
java -version
javac -version
```

#### 3.2 安装 Android SDK
- 方式一：安装 Android Studio（推荐）
  - 下载：https://developer.android.com/studio
  - 安装后会自动配置 SDK

- 方式二：仅安装 SDK Command Line Tools
  - 下载：https://developer.android.com/studio#command-tools

**配置环境变量：**
```bash
# Windows
ANDROID_HOME=C:\Users\YourName\AppData\Local\Android\Sdk
PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools;%PATH%

# 验证
adb version
```

#### 3.3 安装 Android SDK 组件
使用 Android Studio 的 SDK Manager 安装：
- Android SDK Platform-Tools
- Android SDK Build-Tools (最新版本)
- Android SDK Platform (API Level 33 或更高)
- Android Support Repository

或者使用命令行：
```bash
sdkmanager "platform-tools" "platforms;android-33" "build-tools;33.0.0"
```

---

## 🚀 打包步骤

### 步骤 1：进入项目目录
```bash
cd eye-health-platform-uniApp
```

### 步骤 2：安装项目依赖
```bash
npm install
```

### 步骤 3：检查配置

#### 3.1 检查 manifest.json
确保 `manifest.json` 中的 Android 配置正确：
- `appid` 已设置
- `versionName` 和 `versionCode` 已设置
- Android 权限配置正确
- `targetSdkVersion` 和 `minSdkVersion` 已设置

#### 3.2 检查 package.json
确保已添加构建脚本（已完成）：
```json
{
  "scripts": {
    "build:app-android": "uni build -p app-android"
  }
}
```

### 步骤 4：构建 Android App

#### 方式 A：使用 npm 脚本（推荐）
```bash
npm run build:app-android
```

#### 方式 B：直接使用 CLI
```bash
uni build -p app-android
```

### 步骤 5：查看构建结果

构建完成后，APK 文件会生成在：
```
unpackage/dist/build/app-android/
```

**注意：** CLI 构建生成的是未签名的 APK，需要签名后才能安装。

---

## 🔐 APK 签名

### 方法一：使用 jarsigner（JDK 自带）

#### 1. 生成签名密钥（如果还没有）
```bash
keytool -genkey -v -keystore eye-health.keystore -alias eye-health -keyalg RSA -keysize 2048 -validity 10000
```

**参数说明：**
- `-keystore`: 密钥库文件名
- `-alias`: 密钥别名
- `-validity`: 有效期（天数）

**填写信息：**
- 密钥库密码：设置一个强密码（记住它！）
- 密钥密码：可以与密钥库密码相同
- 姓名、组织等信息：按实际情况填写

#### 2. 签名 APK
```bash
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore eye-health.keystore -signedjar app-signed.apk app-unsigned.apk eye-health
```

**参数说明：**
- `-keystore`: 密钥库文件路径
- `-signedjar`: 签名后的 APK 文件名
- `app-unsigned.apk`: 未签名的 APK 文件
- `eye-health`: 密钥别名

#### 3. 验证签名
```bash
jarsigner -verify -verbose -certs app-signed.apk
```

### 方法二：使用 apksigner（Android SDK 工具，推荐）

#### 1. 签名 APK
```bash
apksigner sign --ks eye-health.keystore --ks-key-alias eye-health --out app-signed.apk app-unsigned.apk
```

#### 2. 验证签名
```bash
apksigner verify --verbose app-signed.apk
```

### 方法三：使用 Android Studio（图形界面）

1. 打开 Android Studio
2. `Build` → `Generate Signed Bundle / APK`
3. 选择 `APK`
4. 选择密钥库文件，输入密码
5. 选择构建类型（Release）
6. 点击 `Finish`

---

## 📝 自动化打包脚本

### Windows 批处理脚本

创建 `build-android.bat`：

```batch
@echo off
echo ====================================
echo uniApp Android 打包脚本
echo ====================================

echo [1/4] 检查环境...
node -v
if %errorlevel% neq 0 (
    echo 错误: 未安装 Node.js
    pause
    exit /b 1
)

echo [2/4] 安装依赖...
call npm install
if %errorlevel% neq 0 (
    echo 错误: 依赖安装失败
    pause
    exit /b 1
)

echo [3/4] 构建 Android App...
call npm run build:app-android
if %errorlevel% neq 0 (
    echo 错误: 构建失败
    pause
    exit /b 1
)

echo [4/4] 构建完成！
echo APK 文件位置: unpackage\dist\build\app-android\
echo.
echo 注意: 生成的 APK 需要签名后才能安装
echo.

pause
```

### PowerShell 脚本

创建 `build-android.ps1`：

```powershell
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "uniApp Android 打包脚本" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan

Write-Host "`n[1/4] 检查环境..." -ForegroundColor Yellow
try {
    $nodeVersion = node -v
    Write-Host "Node.js 版本: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "错误: 未安装 Node.js" -ForegroundColor Red
    exit 1
}

Write-Host "`n[2/4] 安装依赖..." -ForegroundColor Yellow
npm install
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: 依赖安装失败" -ForegroundColor Red
    exit 1
}

Write-Host "`n[3/4] 构建 Android App..." -ForegroundColor Yellow
npm run build:app-android
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: 构建失败" -ForegroundColor Red
    exit 1
}

Write-Host "`n[4/4] 构建完成！" -ForegroundColor Green
Write-Host "APK 文件位置: unpackage\dist\build\app-android\" -ForegroundColor Cyan
Write-Host "`n注意: 生成的 APK 需要签名后才能安装" -ForegroundColor Yellow
```

### 签名脚本

创建 `sign-apk.bat`：

```batch
@echo off
setlocal

set KEYSTORE=eye-health.keystore
set ALIAS=eye-health
set UNSIGNED_APK=unpackage\dist\build\app-android\app-release-unsigned.apk
set SIGNED_APK=unpackage\dist\build\app-android\app-release-signed.apk

echo ====================================
echo APK 签名脚本
echo ====================================

if not exist "%UNSIGNED_APK%" (
    echo 错误: 未找到 APK 文件: %UNSIGNED_APK%
    pause
    exit /b 1
)

if not exist "%KEYSTORE%" (
    echo 错误: 未找到密钥库文件: %KEYSTORE%
    echo.
    echo 正在生成新的密钥库...
    keytool -genkey -v -keystore %KEYSTORE% -alias %ALIAS% -keyalg RSA -keysize 2048 -validity 10000
    if %errorlevel% neq 0 (
        echo 错误: 密钥库生成失败
        pause
        exit /b 1
    )
)

echo.
echo 正在签名 APK...
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %KEYSTORE% -signedjar %SIGNED_APK% %UNSIGNED_APK% %ALIAS%

if %errorlevel% neq 0 (
    echo 错误: 签名失败
    pause
    exit /b 1
)

echo.
echo 正在验证签名...
jarsigner -verify -verbose -certs %SIGNED_APK%

if %errorlevel% neq 0 (
    echo 警告: 签名验证失败
) else (
    echo.
    echo ====================================
    echo 签名完成！
    echo ====================================
    echo 已签名的 APK: %SIGNED_APK%
)

pause
```

---

## 🔧 常见问题解决

### 1. 构建失败：找不到 Android SDK

**解决方案：**
```bash
# 设置环境变量
set ANDROID_HOME=C:\Users\YourName\AppData\Local\Android\Sdk
set PATH=%ANDROID_HOME%\platform-tools;%PATH%
```

### 2. 构建失败：找不到 JDK

**解决方案：**
```bash
# 设置环境变量
set JAVA_HOME=C:\Program Files\Java\jdk-11
set PATH=%JAVA_HOME%\bin;%PATH%
```

### 3. 构建失败：模块找不到

**解决方案：**
```bash
# 清理并重新安装依赖
rm -rf node_modules package-lock.json
npm install
```

### 4. APK 安装失败：未签名

**解决方案：**
- 使用 `jarsigner` 或 `apksigner` 签名 APK
- 或者使用 Android Studio 签名

### 5. 构建速度慢

**优化建议：**
- 使用国内 npm 镜像：
```bash
npm config set registry https://registry.npmmirror.com
```
- 清理缓存：
```bash
npm cache clean --force
```

### 6. 内存不足错误

**解决方案：**
增加 Node.js 内存限制：
```bash
set NODE_OPTIONS=--max-old-space-size=4096
npm run build:app-android
```

---

## 📦 完整打包流程示例

```bash
# 1. 进入项目目录
cd eye-health-platform-uniApp

# 2. 安装依赖（首次或更新后）
npm install

# 3. 构建 Android App
npm run build:app-android

# 4. 签名 APK（如果已配置密钥库）
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore eye-health.keystore -signedjar app-signed.apk unpackage\dist\build\app-android\app-release-unsigned.apk eye-health

# 5. 验证签名
jarsigner -verify -verbose -certs app-signed.apk

# 6. 安装到设备（需要连接 Android 设备）
adb install app-signed.apk
```

---

## 🎯 下一步

1. **测试 APK**：在 Android 设备上安装并测试
2. **配置 CI/CD**：使用 GitHub Actions 或其他 CI 工具自动化打包
3. **优化性能**：分析 APK 大小，优化资源文件
4. **发布应用**：准备发布到应用商店

---

## 📚 参考资源

- [uniApp 官方文档](https://uniapp.dcloud.net.cn/)
- [Android 开发者文档](https://developer.android.com/)
- [APK 签名指南](https://developer.android.com/studio/publish/app-signing)

---

## ⚠️ 重要提示

1. **密钥库安全**：妥善保管密钥库文件和密码，丢失后无法更新应用
2. **版本号管理**：每次发布前更新 `versionCode` 和 `versionName`
3. **测试充分**：在多个 Android 版本和设备上测试
4. **权限申请**：确保所有权限在 `manifest.json` 中正确配置



