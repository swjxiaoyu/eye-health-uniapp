# CLI 打包问题解决方案

## 当前问题

使用 `npm run build:app-android` 时遇到以下错误：
```
Cannot find module '@dcloudio\uni-app\dist\uni-app.es.js'
```

## 问题原因

Vue 3 + Vite 的 uniApp 项目使用 `@dcloudio/vite-plugin-uni`，但 CLI 工具期望找到 `@dcloudio/uni-app` 的特定文件结构，存在版本不匹配问题。

## 解决方案

### 方案一：使用 HBuilderX 离线打包（推荐）⭐⭐⭐⭐⭐

**优点：**
- 完全控制打包过程
- 可以调试原生代码
- 适合 Vue 3 项目

**步骤：**
1. 在 HBuilderX 中打开项目
2. 发行 → 原生 App-本地打包 → 生成本地打包 App 资源
3. 选择 Android 平台
4. 导出到指定目录
5. 在 Android Studio 中打开并打包

### 方案二：修复依赖问题

尝试安装正确版本的依赖：

```bash
npm install @dcloudio/uni-app@latest --save-dev --legacy-peer-deps
npm install @dcloudio/uni-components@latest --save-dev --legacy-peer-deps
```

然后重新构建。

### 方案三：使用 HBuilderX 云打包

如果之前的问题已解决，可以直接使用 HBuilderX 的云打包功能。

## 推荐操作

**建议使用方案一（HBuilderX 离线打包）**，因为：
1. 完全本地控制
2. 可以查看详细日志
3. 适合调试问题
4. 不依赖云服务



