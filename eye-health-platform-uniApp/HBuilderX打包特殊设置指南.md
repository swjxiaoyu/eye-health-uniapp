# HBuilderX 打包 UniApp 项目的特殊设置指南

## 📋 概述
本文档详细说明使用 HBuilderX 打包此 UniApp 项目时需要特别注意的配置项。

---

## 第一部分：manifest.json 配置检查

### 1. 应用基本信息 ✅
**位置：** `manifest.json` 根节点

**当前配置：**
```json
{
    "name": "眼健康平台",
    "appid": "__UNI__63F876A",
    "description": "全球去中心化眼健康平台移动端",
    "versionName": "1.0.0",
    "versionCode": "100",
    "vueVersion": "3"
}
```

**检查项：**
- ✅ `appid` 已设置（必须）
- ✅ `versionName` 和 `versionCode` 已设置（必须）
- ✅ `vueVersion` 设置为 "3"（Vue 3 项目）

---

### 2. 启动屏配置 ⚠️（重要）
**位置：** `manifest.json` → `app-plus` → `splashscreen`

**当前配置：**
```json
"splashscreen": {
    "alwaysShowBeforeRender": false,
    "waiting": false,
    "autoclose": true,
    "delay": 500
}
```

**说明：**
- ✅ `alwaysShowBeforeRender: false` - 不强制显示启动屏
- ✅ `waiting: false` - 不等待渲染完成
- ✅ `autoclose: true` - 自动关闭启动屏
- ✅ `delay: 500` - 延迟 500ms 关闭

**⚠️ 注意事项：**
- 如果遇到启动屏卡住的问题，可以尝试：
  - 将 `delay` 增加到 `1000` 或 `2000`
  - 或者在 `App.vue` 的 `onLaunch` 中手动关闭启动屏（已实现）

---

### 3. 优化配置 ⚠️（重要）
**位置：** `manifest.json` → `app-plus` → `optimization`

**当前配置：**
```json
"optimization": {
    "subPackages": false
}
```

**说明：**
- ✅ `subPackages: false` - 禁用分包，避免代码分割问题
- 这个设置有助于解决 "Invalid value 'iife' for option 'output.format'" 错误

**⚠️ 注意事项：**
- 如果项目很大，禁用分包可能导致首次加载较慢
- 但对于解决打包问题，这是必要的设置

---

### 4. Android 权限配置 ✅
**位置：** `manifest.json` → `app-plus` → `distribute` → `android` → `permissions`

**当前配置的权限：**
- ✅ INTERNET - 网络访问
- ✅ ACCESS_NETWORK_STATE - 网络状态
- ✅ CAMERA - 相机
- ✅ READ_PHONE_STATE - 读取手机状态
- ✅ 等等...

**检查项：**
- ✅ 所有需要的权限都已配置
- ✅ 权限格式正确（XML 格式）

---

### 5. Android SDK 版本配置 ✅
**位置：** `manifest.json` → `app-plus` → `distribute` → `android`

**当前配置：**
```json
"android": {
    "abiFilters": ["armeabi-v7a", "arm64-v8a", "x86"],
    "targetSdkVersion": 33,
    "minSdkVersion": 21
}
```

**说明：**
- ✅ `targetSdkVersion: 33` - 目标 Android 13
- ✅ `minSdkVersion: 21` - 最低支持 Android 5.0
- ✅ `abiFilters` - 支持 ARM 和 x86 架构

**⚠️ 注意事项：**
- `targetSdkVersion` 不能低于 30（Google Play 要求）
- `minSdkVersion` 21 可以覆盖大部分设备

---

## 第二部分：vite.config.js 配置

### 当前配置 ✅
**文件位置：** `vite.config.js`

**当前配置：**
```javascript
export default defineConfig({
  plugins: [uni()],
  build: {
    cssCodeSplit: false,  // 禁用 CSS 代码分割
    rollupOptions: {
      output: {
        manualChunks: undefined,  // 禁用代码分割
        inlineDynamicImports: true  // 内联动态导入
      }
    },
    chunkSizeWarningLimit: 2000
  },
  optimizeDeps: {
    exclude: ['@element-plus/icons-vue']
  }
})
```

**说明：**
- ✅ `cssCodeSplit: false` - 禁用 CSS 代码分割，避免打包问题
- ✅ `inlineDynamicImports: true` - 内联动态导入，避免代码分割
- ✅ `manualChunks: undefined` - 禁用手动代码分割

**⚠️ 注意事项：**
- 这些配置是为了解决 "Invalid value 'iife' for option 'output.format'" 错误
- 如果移除这些配置，可能会再次出现打包错误

---

## 第三部分：代码层面的特殊设置

### 1. main.js 配置 ✅
**文件位置：** `main.js`

**当前配置：**
```javascript
import { createSSRApp } from 'vue'

export function createApp() {
  const app = createSSRApp(App)
  return { app }
}
```

**说明：**
- ✅ 使用 `createSSRApp`（UniApp Vue 3 必须）
- ✅ 导出 `createApp` 函数（UniApp 要求）

**⚠️ 注意事项：**
- UniApp Vue 3 项目必须使用 `createSSRApp`
- 不能使用普通的 `createApp`

---

### 2. App.vue 启动屏关闭逻辑 ✅
**文件位置：** `App.vue`

**当前配置：**
```javascript
onLaunch() {
  // #ifdef APP-PLUS
  setTimeout(() => {
    try {
      if (typeof plus !== 'undefined' && plus.navigator) {
        plus.navigator.closeSplashscreen()
      }
    } catch (e) {
      console.error('App: 关闭启动屏失败', e)
    }
  }, 200)
  // #endif
}
```

**说明：**
- ✅ 在 `onLaunch` 中手动关闭启动屏
- ✅ 使用条件编译 `#ifdef APP-PLUS`
- ✅ 添加了错误处理

**⚠️ 注意事项：**
- 如果启动屏仍然卡住，可以增加延迟时间（如 500ms 或 1000ms）
- 确保 `plus` 对象已就绪

---

### 3. 区块链功能已禁用 ✅
**说明：**
- 为了避免在 App 环境中访问全局对象导致错误，区块链功能已暂时禁用
- 相关文件：
  - `utils/blockchain.js` - 返回空实现
  - `utils/wallet-connection-uniapp.js` - 返回空实现
  - `utils/wallet-store.js` - 返回空实现

**⚠️ 注意事项：**
- 如果需要重新启用区块链功能，需要：
  1. 恢复这些文件的原始代码
  2. 确保动态导入不会导致代码分割问题
  3. 确保不会在模块导入时访问全局对象

---

## 第四部分：HBuilderX 打包设置

### 1. 打包前检查清单

#### ✅ 必须检查的项：
- [ ] `manifest.json` 中的 `appid` 已设置
- [ ] `versionName` 和 `versionCode` 已设置
- [ ] `vueVersion` 设置为 "3"
- [ ] `optimization.subPackages` 设置为 `false`
- [ ] `splashscreen` 配置正确
- [ ] Android 权限配置完整
- [ ] `targetSdkVersion` 和 `minSdkVersion` 已设置
- [ ] `vite.config.js` 中已禁用代码分割

#### ⚠️ 建议检查的项：
- [ ] 项目依赖已安装（`npm install`）
- [ ] 没有编译错误
- [ ] 启动屏关闭逻辑已添加
- [ ] 区块链功能已禁用（如果不需要）

---

### 2. HBuilderX 云打包设置

#### 步骤 1：打开项目
1. 打开 HBuilderX
2. `文件` → `打开目录`
3. 选择项目目录：`eye-health-platform-uniApp`

#### 步骤 2：检查配置
1. 右键点击项目根目录
2. 选择 `manifest.json` → `源码视图`
3. 检查所有配置项（参考上面的检查清单）

#### 步骤 3：发行设置
1. 点击顶部菜单：`发行`
2. 选择：`原生 App-云打包`
3. 在弹出的窗口中：

**Android 打包设置：**
- **打包类型：** 选择 `正式版` 或 `自定义调试基座`
- **Android 包名：** 自动从 `appid` 生成（如：`io.dcloud.UNI63F876A`）
- **应用版本名称：** `1.0.0`（从 `versionName` 获取）
- **应用版本号：** `100`（从 `versionCode` 获取）
- **Android 证书：** 
  - 如果已有证书，选择证书文件
  - 如果没有，选择 `使用公共测试证书`（仅用于测试）

**⚠️ 重要设置：**
- **代码加密：** 建议关闭（避免影响调试）
- **混淆代码：** 可以开启（正式版建议开启）
- **DCloud AppID：** 确保已登录 DCloud 账号

#### 步骤 4：开始打包
1. 点击 `打包` 按钮
2. 等待打包完成（可能需要几分钟）
3. 打包完成后，点击 `下载` 按钮下载 APK

---

### 3. HBuilderX 本地打包设置

#### 步骤 1：生成本地打包资源
1. 点击顶部菜单：`发行`
2. 选择：`原生 App-本地打包`
3. 选择：`生成本地打包 App 资源`
4. 选择平台：`Android`
5. 选择导出位置
6. 点击 `生成`

#### 步骤 2：在 Android Studio 中打开
参考 `Android Studio完整打包流程.txt` 文档

---

## 第五部分：常见问题和解决方案

### 问题 1：打包时出现 "Invalid value 'iife' for option 'output.format'" 错误
**原因：** 代码分割与 UniApp 的打包格式不兼容

**解决方案：**
1. ✅ 确保 `vite.config.js` 中已设置：
   - `cssCodeSplit: false`
   - `inlineDynamicImports: true`
   - `manualChunks: undefined`
2. ✅ 确保 `manifest.json` 中已设置：
   - `optimization.subPackages: false`

---

### 问题 2：启动屏卡住，一直显示加载动画
**原因：** 启动屏没有正确关闭

**解决方案：**
1. ✅ 检查 `App.vue` 中的启动屏关闭逻辑
2. ✅ 检查 `manifest.json` 中的 `splashscreen` 配置
3. ✅ 尝试增加延迟时间（如 1000ms）
4. ✅ 检查是否有 JavaScript 错误阻止了应用启动

---

### 问题 3：白屏，没有任何内容显示
**原因：** 可能是以下原因之一：
- JavaScript 错误
- 模块导入问题
- 全局对象访问问题

**解决方案：**
1. ✅ 检查浏览器控制台或 HBuilderX 控制台的错误信息
2. ✅ 确保区块链功能已禁用（如果不需要）
3. ✅ 检查 `main.js` 是否正确使用 `createSSRApp`
4. ✅ 检查 `pages.json` 中的首页路径是否正确

---

### 问题 4：网络请求失败
**原因：** Android 9+ 默认不允许 HTTP 请求

**解决方案：**
1. ✅ 确保 API 使用 HTTPS（推荐）
2. ✅ 如果必须使用 HTTP，需要在 `AndroidManifest.xml` 中配置网络安全策略
3. ✅ 检查 `utils/config.js` 中的 API 地址配置

---

### 问题 5：打包后应用无法安装
**原因：** 可能是签名问题或权限问题

**解决方案：**
1. ✅ 检查 Android 设备是否允许安装未知来源的应用
2. ✅ 检查 APK 签名是否正确
3. ✅ 尝试卸载旧版本后再安装

---

## 第六部分：打包优化建议

### 1. 减小 APK 体积
- ✅ 使用 `abiFilters` 限制支持的架构（已配置）
- ✅ 移除未使用的依赖
- ✅ 启用代码混淆（正式版）

### 2. 提高启动速度
- ✅ 禁用分包（已配置）
- ✅ 优化启动屏关闭逻辑（已实现）
- ✅ 减少首屏加载的资源

### 3. 提高稳定性
- ✅ 添加错误处理（已实现）
- ✅ 禁用可能导致问题的功能（区块链功能已禁用）
- ✅ 使用条件编译区分不同平台

---

## 第七部分：打包前最终检查

### 📋 打包前检查清单

#### 配置检查
- [ ] `manifest.json` 配置完整且正确
- [ ] `vite.config.js` 已禁用代码分割
- [ ] `main.js` 使用 `createSSRApp`
- [ ] `App.vue` 包含启动屏关闭逻辑
- [ ] `pages.json` 首页路径正确

#### 代码检查
- [ ] 没有编译错误
- [ ] 没有明显的 JavaScript 错误
- [ ] 区块链功能已禁用（如果不需要）
- [ ] 所有依赖已安装

#### 功能检查
- [ ] H5 版本可以正常运行
- [ ] 主要功能可以正常使用
- [ ] 网络请求可以正常发送

#### 打包设置
- [ ] 已登录 DCloud 账号
- [ ] 已配置 Android 证书（正式版）
- [ ] 版本号已更新（如果需要）

---

## 总结

### ✅ 已完成的特殊设置：
1. **manifest.json：**
   - 启动屏配置优化
   - 禁用分包
   - Android SDK 版本配置
   - 权限配置完整

2. **vite.config.js：**
   - 禁用代码分割
   - 内联动态导入

3. **代码层面：**
   - 使用 `createSSRApp`
   - 启动屏关闭逻辑
   - 区块链功能已禁用

### ⚠️ 打包时需要注意：
1. 确保所有配置都已正确设置
2. 如果遇到问题，参考"常见问题和解决方案"部分
3. 建议先使用"自定义调试基座"测试，确认无误后再打包正式版

### 📝 建议的操作流程：
1. 检查配置清单
2. 在 HBuilderX 中打开项目
3. 检查是否有编译错误
4. 选择打包方式（云打包或本地打包）
5. 配置打包参数
6. 开始打包
7. 测试安装和运行

按照以上设置，应该可以成功打包 UniApp 项目。如果遇到问题，请参考相应的解决方案部分。


