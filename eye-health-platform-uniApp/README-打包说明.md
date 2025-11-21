# 📱 uniApp Android 打包说明

## 🎯 快速开始

### 最简单的方式：HBuilderX 云打包

1. 打开 HBuilderX
2. 打开项目：`eye-health-platform-uniApp`
3. 菜单：**发行** → **原生 App-云打包**
4. 选择 **Android** 平台
5. 选择 **测试包**（首次）或 **正式包**
6. 创建证书（首次打包）
7. 点击 **打包**
8. 等待完成，下载 APK

**详细步骤请查看：`最终打包指南.md`**

---

## 📂 项目文件说明

### 配置文件
- `manifest.json` - 应用配置（已配置好）
- `pages.json` - 页面路由配置
- `package.json` - 项目依赖和脚本
- `vite.config.js` - Vite 构建配置

### 自动化脚本
- `一键打包完整流程.bat` - **推荐使用**，交互式打包菜单
- `build-android.bat` - 自动构建脚本
- `sign-apk.bat` - APK 签名脚本

### 文档
- `最终打包指南.md` - **完整打包流程**（推荐先看这个）
- `使用HBuilderX离线打包指南.md` - 离线打包步骤
- `uniApp-CLI打包详细指南.md` - CLI 打包详细说明
- `CLI打包问题解决方案.md` - CLI 打包问题说明

---

## 🚀 三种打包方式

### 1. HBuilderX 云打包 ⭐⭐⭐⭐⭐（推荐）
- 最简单快捷
- 不需要配置 Android SDK
- 自动处理依赖

### 2. HBuilderX 离线打包 ⭐⭐⭐⭐
- 完全本地控制
- 可以调试原生代码
- 需要 Android Studio

### 3. CLI 命令行打包 ⭐⭐⭐
- 完全自动化
- 需要配置 Android SDK
- 当前存在依赖问题（Vue 3 兼容性）

---

## ⚙️ 环境要求

### 必需
- ✅ Node.js 16+（已安装：v22.19.0）
- ✅ npm（已安装：10.9.3）
- ✅ Java 8+（已安装：17.0.12）
- ✅ HBuilderX（需要手动安装）

### 可选（离线打包需要）
- Android Studio
- Android SDK

---

## 📝 打包前检查

- [ ] 项目在 HBuilderX 中已打开
- [ ] `manifest.json` 配置正确
- [ ] 代码无编译错误
- [ ] API 地址配置正确（`utils/config.js`）
- [ ] 内网穿透服务正常运行

---

## 🔐 签名说明

### 首次打包
- 在 HBuilderX 云打包界面创建证书
- 或使用 `一键打包完整流程.bat` 选项 [2] 创建密钥库

### 签名已生成的 APK
- 使用 `一键打包完整流程.bat` 选项 [3]
- 或使用 `sign-apk.bat` 脚本

---

## 📞 常见问题

### Q: 启动屏卡住怎么办？
A: 检查 `manifest.json` 中的 `splashscreen` 配置，确保 `autoclose: true`

### Q: 打包失败怎么办？
A: 检查网络连接、证书配置，查看 HBuilderX 控制台错误信息

### Q: APK 无法安装？
A: 确保 APK 已签名，检查设备是否允许安装未知来源应用

### Q: API 连接失败？
A: 检查后端服务、内网穿透服务，在 App 的"API 配置"页面修改地址

---

## 📚 详细文档

所有详细文档都在项目根目录：
- `最终打包指南.md` - **完整打包流程**（推荐）
- `使用HBuilderX离线打包指南.md` - 离线打包
- `uniApp-CLI打包详细指南.md` - CLI 打包
- `完整打包流程总结.md` - 流程总结

---

## 🎉 开始打包

**推荐方式：**
1. 双击运行 `一键打包完整流程.bat`
2. 选择选项 [1] 查看 HBuilderX 云打包步骤
3. 按照提示在 HBuilderX 中操作

**或直接查看：**
- 打开 `最终打包指南.md` 查看完整流程

---

**祝您打包顺利！** 🚀



