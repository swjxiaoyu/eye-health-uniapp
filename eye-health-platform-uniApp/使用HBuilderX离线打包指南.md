# 使用 HBuilderX 离线打包 Android APK

由于 Vue 3 + Vite 的 uniApp 项目 CLI 打包存在依赖问题，我们使用 HBuilderX 的离线打包功能。

## 📋 步骤说明

### 方法一：使用 HBuilderX 导出原生项目（推荐）

1. **在 HBuilderX 中打开项目**
   - 打开 HBuilderX
   - 文件 → 打开目录 → 选择 `eye-health-platform-uniApp`

2. **导出原生项目**
   - 菜单：`发行` → `原生 App-本地打包` → `生成本地打包 App 资源`
   - 或者：`发行` → `原生 App-云打包` → 选择 `离线打包`
   - 选择 Android 平台
   - 点击 `打包` 或 `生成`

3. **导出位置**
   - 通常会在 `unpackage/resources/` 目录下生成资源文件
   - 或者会提示您选择导出位置

4. **使用 Android Studio 打包**
   - 打开 Android Studio
   - File → Open → 选择导出的 Android 项目
   - 等待 Gradle 同步
   - Build → Build Bundle(s) / APK(s) → Build APK(s)

### 方法二：直接使用 HBuilderX 云打包（如果之前的问题已解决）

1. **在 HBuilderX 中打开项目**

2. **配置打包**
   - 菜单：`发行` → `原生 App-云打包`
   - 选择 Android 平台
   - 选择测试包或正式包
   - 配置签名证书（正式包需要）

3. **开始打包**
   - 点击 `打包`
   - 等待打包完成
   - 下载 APK 文件

## 🔧 如果遇到启动屏卡住问题

如果云打包后仍然遇到启动屏卡住的问题，可以尝试：

1. **检查 manifest.json 配置**
   - 确保 `splashscreen.autoclose: true`
   - 确保 `splashscreen.delay: 0` 或较小值

2. **简化启动流程**
   - 检查 `main.js` 和 `App.vue` 是否有阻塞操作
   - 确保所有异步操作都有错误处理

3. **使用离线打包**
   - 离线打包可以完全控制打包过程
   - 可以在 Android Studio 中调试



