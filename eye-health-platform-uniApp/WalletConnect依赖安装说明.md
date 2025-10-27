# 📦 WalletConnect 依赖安装说明

## ✅ 需要安装的依赖

### 核心依赖

```bash
# WalletConnect Ethereum Provider
npm install @walletconnect/ethereum-provider

# 或使用 pnpm
pnpm add @walletconnect/ethereum-provider
```

### 版本要求

- `@walletconnect/ethereum-provider`: `^2.0.0`

---

## 📋 完整依赖列表

### 当前项目依赖

在 `package.json` 中添加：

```json
{
  "dependencies": {
    "@walletconnect/ethereum-provider": "^2.0.0",
    "@walletconnect/types": "^2.0.0"
  }
}
```

### 已存在的依赖

```
{
  "dependencies": {
    "ethers": "^6.0.0"  // 区块链交互
  }
}
```

---

## 🚀 安装步骤

### 1. 进入项目目录

```bash
cd eye-health-platform-uniApp
```

### 2. 安装依赖

```bash
# 使用 npm
npm install

# 或使用 pnpm（推荐）
pnpm install
```

### 3. 验证安装

```bash
# 检查安装的包
npm list @walletconnect/ethereum-provider
```

---

## ⚠️ 注意事项

### 1. 项目ID配置

**重要**：需要在 `utils/walletConnect.js` 中配置正确的项目ID

```javascript
const PROJECT_ID = '4744cac4136b8c3cd7d65c4d9c9821ab' // 测试用的ID

// 生产环境请注册自己的项目ID：
// 1. 访问 https://cloud.walletconnect.com/
// 2. 创建项目
// 3. 获取项目ID
// 4. 替换上面的测试ID
```

### 2. 网络配置

确保配置了正确的链ID：

```javascript
const POLYGON_AMOY_CHAIN_ID = 80002 // Polygon Amoy测试网
```

### 3. 平台兼容性

- ✅ **H5**: 完全支持（需要摄像头权限）
- ✅ **微信小程序**: 不支持（会降级）
- ✅ **App**: 完全支持

---

## 🔧 开发配置

### 在 `vite.config.js` 中添加优化

```javascript
export default {
  build: {
    rollupOptions: {
      external: ['@walletconnect/ethereum-provider']
    }
  }
}
```

---

## 📱 平台差异处理

### H5环境
- 需要安装WalletConnect依赖
- 需要摄像头权限（扫码）

### 小程序环境
- 不需要WalletConnect依赖
- 会使用传统登录降级

### App环境
- 需要安装WalletConnect依赖
- 支持完整功能

---

## 🎯 快速测试

### 测试WalletConnect登录

1. 启动开发服务器
2. 打开登录页面
3. 点击"WalletConnect"按钮
4. 确认二维码显示
5. 使用手机钱包扫码
6. 验证连接成功

### 测试MetaMask登录

1. 在浏览器中打开（需要安装了MetaMask）
2. 点击"MetaMask"按钮
3. 确认MetaMask弹窗
4. 授权连接
5. 验证连接成功

---

## 💡 故障排查

### 问题1: 安装失败

```bash
# 清除缓存后重新安装
npm cache clean --force
rm -rf node_modules
npm install
```

### 问题2: 模块找不到

```javascript
// 检查导入路径
import { EthereumProvider } from '@walletconnect/ethereum-provider'

// 如果是动态导入
const { EthereumProvider } = await import('@walletconnect/ethereum-provider')
```

### 问题3: 编译错误

```javascript
// 可能是版本不兼容，尝试降级
npm install @walletconnect/ethereum-provider@1.8.0
```

---

## ✅ 验证安装

### 检查依赖

```bash
# 查看所有依赖
npm list --depth=0

# 查看WalletConnect依赖
npm list @walletconnect/ethereum-provider

# 查看ethers依赖
npm list ethers
```

### 检查导入

在代码中验证：

```javascript
// 在浏览器控制台运行
console.log('EthereumProvider:', typeof window.EthereumProvider)

// 如果出现错误，说明安装有问题
```

---

## 📚 参考资料

### 官方文档
- WalletConnect: https://docs.walletconnect.com/
- EthereumProvider: https://docs.walletconnect.com/2.0/web/react/dapp/installation

### 相关项目
- sleep-walletconnect-master: 参考实现
- eye-health-blockchain: 区块链合约

---

**最后更新**：2024年1月  
**版本**：v1.0  

安装完成后，即可使用WalletConnect登录功能！🎉

