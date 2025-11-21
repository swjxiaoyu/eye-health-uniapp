# 🚀 uniApp CLI 打包快速开始

## 第一步：安装 uniApp CLI

```bash
# 全局安装 uniApp CLI
npm install -g @dcloudio/uvm
uvm
npm install -g @dcloudio/cli

# 验证安装
uni -v
```

## 第二步：安装 Android 开发环境

### 必需组件：
1. **JDK 8 或 11**
   - 下载：https://www.oracle.com/java/technologies/downloads/
   - 配置环境变量：`JAVA_HOME` 和 `PATH`

2. **Android SDK**
   - 推荐：安装 Android Studio（自动配置 SDK）
   - 下载：https://developer.android.com/studio
   - 配置环境变量：`ANDROID_HOME` 和 `PATH`

### 验证环境：
```bash
java -version
adb version
```

## 第三步：打包 APK

### 方式一：使用自动化脚本（推荐）

**Windows 批处理：**
```bash
# 双击运行或在命令行执行
build-android.bat
```

**PowerShell：**
```powershell
.\build-android.ps1
```

### 方式二：手动执行

```bash
# 1. 进入项目目录
cd eye-health-platform-uniApp

# 2. 安装依赖（首次或更新后）
npm install

# 3. 构建 Android App
npm run build:app-android
```

## 第四步：签名 APK

构建完成后，APK 位于：`unpackage\dist\build\app-android\`

**使用签名脚本：**
```bash
sign-apk.bat
```

**手动签名：**
```bash
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore eye-health.keystore -signedjar app-signed.apk app-unsigned.apk eye-health
```

## 第五步：安装测试

```bash
# 连接 Android 设备后
adb install app-signed.apk
```

---

## ⚠️ 常见问题

### 1. 找不到 uni 命令
```bash
# 重新安装 CLI
npm install -g @dcloudio/cli
```

### 2. 构建失败：找不到 Android SDK
- 检查 `ANDROID_HOME` 环境变量
- 确保 Android SDK 已正确安装

### 3. 构建失败：找不到 JDK
- 检查 `JAVA_HOME` 环境变量
- 确保 JDK 已正确安装

### 4. APK 无法安装
- 确保 APK 已签名
- 检查设备是否允许安装未知来源应用

---

## 📚 详细文档

查看 `uniApp-CLI打包详细指南.md` 获取完整说明。

---

## 🎯 下一步

1. ✅ 安装 uniApp CLI
2. ✅ 配置 Android 环境
3. ✅ 运行打包脚本
4. ✅ 签名 APK
5. ✅ 测试安装



