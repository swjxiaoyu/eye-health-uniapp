# 🔐 WalletConnect登录使用指南

## 📖 功能说明

眼健康平台现已支持3种登录方式：
1. **传统登录** - 用户名+密码
2. **WalletConnect** - 扫码连接移动端钱包
3. **MetaMask** - 浏览器钱包扩展

---

## 🚀 快速开始

### 安装依赖

```bash
# 进入项目目录
cd eye-health-platform-uniApp

# 安装 WalletConnect 依赖
npm install @walletconnect/ethereum-provider

# 如果使用 pnpm
pnpm install @walletconnect/ethereum-provider
```

### 登录方式

#### 方式1: 传统登录（最简单）

**适用人群**：所有用户

**步骤**：
1. 打开登录页面
2. 输入用户名和密码
3. 勾选"记住我"（可选）
4. 点击"登录"按钮
5. 完成！

**优点**：
- ✅ 简单快速
- ✅ 不需要安装任何工具
- ✅ 所有平台都支持

---

#### 方式2: WalletConnect登录（扫码连接）

**适用人群**：手机用户，已安装钱包App

**步骤**：
1. 打开登录页面
2. 点击"WalletConnect"按钮（🔗图标）
3. 使用手机钱包App扫描二维码
4. 在手机钱包中确认连接
5. 自动跳转到首页

**支持的钱包**：
- MetaMask Mobile
- Trust Wallet
- Coinbase Wallet
- OKX Wallet
- ImToken
- Rainbow
- Argent
- 等所有支持WalletConnect的钱包

**优点**：
- ✅ 不需要浏览器扩展
- ✅ 使用手机钱包，更安全
- ✅ 支持多种钱包

---

#### 方式3: MetaMask登录（浏览器扩展）

**适用人群**：桌面端用户，已安装MetaMask扩展

**步骤**：
1. 在浏览器中打开登录页面
2. 点击"MetaMask"按钮（🦊图标）
3. 在MetaMask弹窗中确认连接
4. 授权访问账户
5. 自动跳转到首页

**优点**：
- ✅ 一键连接
- ✅ 桌面端体验最佳
- ✅ 无需扫码

---

## 🎯 推荐使用场景

### 普通用户
👉 **使用传统登录**

- 简单快速
- 不需要学习区块链知识
- 适合日常使用

### 移动端用户
👉 **使用WalletConnect**

- 扫码连接，方便快捷
- 使用手机钱包App
- 支持多种钱包选择

### 桌面端Web3用户
👉 **使用MetaMask**

- 浏览器一键连接
- 专为Web3用户设计
- 体验流畅

---

## ⚠️ 注意事项

### WalletConnect使用注意
1. **手机需要安装钱包App**
   - 推荐：MetaMask Mobile
   - 下载地址：https://metamask.io/download/

2. **需要摄像头权限**
   - 首次使用需要授权摄像头
   - 用于扫描二维码

3. **网络要求**
   - 需要连接到Polygon Amoy测试网
   - 自动切换（首次连接时）

### MetaMask使用注意
1. **需要安装浏览器扩展**
   - Chrome: https://chrome.google.com/webstore/detail/metamask
   - Edge: https://microsoftedge.microsoft.com/addons/detail/metamask
   - Firefox: https://addons.mozilla.org/firefox/addon/ether-metamask/

2. **需要测试币**
   - 访问 https://faucet.polygon.technology/
   - 获取免费的测试MATIC币

3. **网络配置**
   - 添加Polygon Amoy测试网
   - 网络会自动切换（首次连接时）

---

## 📋 常见问题

### Q1: WalletConnect二维码不显示？
**A**: 
1. 检查浏览器是否授权摄像头权限
2. 尝试刷新页面
3. 检查网络连接

### Q2: MetaMask连接失败？
**A**:
1. 确认已安装MetaMask扩展
2. 确认已切换到正确的网络
3. 尝试断开后重新连接

### Q3: 忘记密码怎么办？
**A**:
1. 使用传统登录方式
2. 点击"忘记密码？"链接
3. 按照提示重置密码

### Q4: 哪种登录方式最安全？
**A**: 
- **传统登录**：适合日常使用
- **WalletConnect**：适合区块链功能，更安全
- **MetaMask**：适合桌面端Web3用户

### Q5: 可以同时使用多种登录方式吗？
**A**:
- 可以，但会自动断开之前的连接
- 建议选择一种方式并保持一致

---

## 💡 使用技巧

### 技巧1: 快速切换登录方式
- 先尝试最简单的方式（传统登录）
- 需要区块链功能时再连接钱包

### 技巧2: 记住登录状态
- 传统登录：勾选"记住我"
- 钱包登录：会自动记住连接状态

### 技巧3: 数据同步
- 传统登录和钱包登录的数据是独立的
- 建议选择一种方式并持续使用

---

## 🎓 学习资源

### WalletConnect文档
- 官网：https://walletconnect.com/
- 文档：https://docs.walletconnect.com/

### MetaMask文档
- 官网：https://metamask.io/
- 文档：https://docs.metamask.io/

### Polygon Amoy测试网
- 浏览器：https://amoy.polygonscan.com/
- 水龙头：https://faucet.polygon.technology/

---

**最后更新**：2024年1月  
**版本**：v1.0  

🚀 **开始使用**：打开登录页面，选择您喜欢的方式登录！

