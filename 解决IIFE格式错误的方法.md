# 解决 IIFE 格式错误的方法

## 🔴 错误信息
```
Invalid value "iife" for option "output.format" - UMD and IIFE output formats are not supported for code-splitting builds.
```

## 📋 解决方案

### 方案一：使用 HBuilderX 云打包（推荐）

**不使用本地编译，直接使用云打包：**

1. **打开 HBuilderX**
2. **选择项目** `eye-health-platform-uniApp`
3. **发行 → 原生 App-云打包**
4. **选择 Android**
5. **选择打包类型**（测试包或正式包）
6. **点击打包**

**优点**：
- 云打包使用 DCloud 的服务器，配置更稳定
- 不需要本地配置复杂的构建环境
- 避免本地构建配置冲突

---

### 方案二：清理并重新编译

1. **清理项目缓存**
   - 在 HBuilderX 中：**项目 → 清理 → 清理项目缓存**

2. **删除编译产物**
   ```bash
   # 删除 unpackage/dist 文件夹
   Remove-Item -Recurse -Force eye-health-platform-uniApp\unpackage\dist
   ```

3. **重新编译**
   - 在 HBuilderX 中重新运行项目

---

### 方案三：检查 HBuilderX 版本

**可能的原因**：HBuilderX 版本过旧或过新，导致构建配置不兼容。

1. **检查 HBuilderX 版本**
   - 帮助 → 关于 HBuilderX
   - 查看版本号

2. **更新 HBuilderX**
   - 帮助 → 检查更新
   - 或访问官网下载最新版本

3. **建议版本**
   - HBuilderX 3.0+ 版本
   - 或使用稳定版本（非 Alpha/Beta）

---

### 方案四：修改 manifest.json 配置

在 `manifest.json` 的 `app-plus` 配置中添加：

```json
{
  "app-plus": {
    "optimization": {
      "subPackages": false
    }
  }
}
```

---

### 方案五：临时禁用动态导入（如果其他方案都不行）

如果问题是由动态导入引起的，可以临时将动态导入改为静态导入：

**修改 `utils/blockchain.js`：**

将：
```javascript
const module = await import('./contracts/EyeHealthData.json')
```

改为：
```javascript
import EyeHealthDataABI from './contracts/EyeHealthData.json'
const module = { default: EyeHealthDataABI }
```

**注意**：这需要修改多个文件，工作量较大。

---

## 🎯 推荐操作顺序

1. **首先尝试**：使用 HBuilderX 云打包（方案一）
2. **如果不行**：清理缓存并重新编译（方案二）
3. **如果还不行**：检查并更新 HBuilderX 版本（方案三）
4. **最后手段**：修改 manifest.json 或代码（方案四、五）

---

## 💡 为什么推荐云打包？

- ✅ 不需要本地配置复杂的构建环境
- ✅ 避免本地构建配置冲突
- ✅ 使用 DCloud 官方构建服务器，更稳定
- ✅ 支持多种打包类型和证书管理
- ✅ 适合快速打包测试

---

## 📝 云打包步骤详解

1. **打开 HBuilderX**
2. **选择项目**：`eye-health-platform-uniApp`
3. **点击菜单**：**发行 → 原生 App-云打包**
4. **配置打包信息**：
   - 选择 **Android**
   - 选择 **打包类型**（测试包/正式包）
   - 如果是首次打包，需要创建证书
5. **点击打包**
6. **等待打包完成**（通常 5-10 分钟）
7. **下载 APK**

---

**建议优先使用云打包，这是最简单可靠的方法！**





