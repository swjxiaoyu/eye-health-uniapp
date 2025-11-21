# APK 打包和内网穿透完整方案

## 📋 方案概述

本方案提供三种方式让手机通过移动数据连接到运行在电脑上的后端服务：

1. **方案一：内网穿透（推荐）** - 使用 ngrok 或 frp
2. **方案二：手机热点** - 让电脑连接手机热点
3. **方案三：云服务器中转** - 使用云服务器作为中转

---

## 🚀 方案一：内网穿透（推荐）

### 1.1 使用 ngrok（最简单）

#### 步骤1：注册并安装 ngrok

1. **注册账号**
   - 访问：https://ngrok.com/
   - 注册免费账号
   - 获取 authtoken

2. **下载 ngrok**
   - Windows: 下载 https://ngrok.com/download
   - 解压到任意目录（如 `C:\ngrok\`）

3. **配置 authtoken**
   ```bash
   ngrok config add-authtoken YOUR_AUTH_TOKEN
   ```

#### 步骤2：启动内网穿透

```bash
# 在电脑上运行（后端运行在 8080 端口）
ngrok http 8080
```

**输出示例：**
```
Forwarding  https://xxxx-xx-xx-xx-xx.ngrok-free.app -> http://localhost:8080
```

**复制这个 URL**（例如：`https://xxxx-xx-xx-xx-xx.ngrok-free.app`）

#### 步骤3：配置前端 API 地址

修改 `eye-health-platform-uniApp/utils/api.js`：

```javascript
// 根据环境动态配置 BASE_URL
const getBaseUrl = () => {
  // #ifdef APP-PLUS
  // 生产环境：使用内网穿透地址或云服务器地址
  // 可以通过 uni.getStorageSync 动态设置，或使用配置文件
  const customUrl = uni.getStorageSync('API_BASE_URL')
  if (customUrl) {
    return customUrl
  }
  // 默认使用内网穿透地址（需要替换为你的 ngrok 地址）
  return 'https://xxxx-xx-xx-xx-xx.ngrok-free.app/api'
  // #endif
  
  // #ifdef H5
  // H5 环境：开发时使用 localhost，生产时使用实际地址
  if (process.env.NODE_ENV === 'development') {
    return 'http://localhost:8080/api'
  }
  return 'https://xxxx-xx-xx-xx-xx.ngrok-free.app/api'
  // #endif
  
  // 默认值
  return 'http://localhost:8080/api'
}

const BASE_URL = getBaseUrl()
```

#### 步骤4：处理 ngrok 的浏览器警告

ngrok 免费版会在浏览器显示警告页面，需要在请求头中添加：

```javascript
// 在 api.js 的请求头中添加
const header = {
  'Content-Type': 'application/json',
  'ngrok-skip-browser-warning': 'true', // 跳过 ngrok 浏览器警告
  ...options.header
}
```

### 1.2 使用 frp（更稳定，推荐）

#### 步骤1：准备云服务器（可选）

如果有云服务器，可以使用 frp 自建内网穿透，更稳定且无限制。

#### 步骤2：下载 frp

- 访问：https://github.com/fatedier/frp/releases
- 下载对应版本（Windows 下载 `frp_xxx_windows_amd64.zip`）

#### 步骤3：配置 frp

**服务端配置（如果有云服务器）：**

`frps.ini`:
```ini
[common]
bind_port = 7000
token = your_secret_token
```

**客户端配置（你的电脑）：**

`frpc.ini`:
```ini
[common]
server_addr = your_server_ip
server_port = 7000
token = your_secret_token

[eye-health-backend]
type = tcp
local_ip = 127.0.0.1
local_port = 8080
remote_port = 8080
```

#### 步骤4：启动 frp

```bash
# 客户端（你的电脑）
frpc.exe -c frpc.ini
```

---

## 📱 方案二：手机热点（最简单，但需要 WiFi）

### 步骤1：开启手机热点

1. 打开手机设置
2. 开启个人热点
3. 记录热点名称和密码

### 步骤2：电脑连接手机热点

1. 在电脑上连接手机热点
2. 查看电脑的 IP 地址（通常是 `192.168.43.x` 或 `192.168.137.x`）

**Windows 查看 IP：**
```bash
ipconfig
# 找到 "无线局域网适配器 WLAN" 下的 IPv4 地址
```

### 步骤3：配置前端

修改 `api.js`：
```javascript
// 使用电脑在热点网络中的 IP
const BASE_URL = 'http://192.168.43.100:8080/api'  // 替换为你的实际 IP
```

**注意**：此方案需要手机和电脑在同一网络，如果手机使用移动数据，电脑需要连接手机热点。

---

## ☁️ 方案三：云服务器中转（最稳定）

如果有云服务器，可以将后端部署到云服务器，或使用云服务器作为反向代理。

---

## 📦 APK 打包步骤

### 步骤1：配置 manifest.json

确保 `manifest.json` 中的 Android 配置正确：

```json
{
  "app-plus": {
    "distribute": {
      "android": {
        "permissions": [
          "<uses-permission android:name=\"android.permission.INTERNET\"/>",
          "<uses-permission android:name=\"android.permission.ACCESS_NETWORK_STATE\"/>",
          "<uses-permission android:name=\"android.permission.ACCESS_WIFI_STATE\"/>"
        ],
        "abiFilters": ["armeabi-v7a", "arm64-v8a", "x86"],
        "targetSdkVersion": 33,
        "minSdkVersion": 21
      }
    }
  }
}
```

### 步骤2：创建环境配置文件

创建 `eye-health-platform-uniApp/utils/config.js`：

```javascript
/**
 * 应用配置
 * 支持动态配置 API 地址
 */

// 默认配置
const defaultConfig = {
  // 开发环境
  development: {
    baseUrl: 'http://localhost:8080/api'
  },
  // 生产环境（打包时使用）
  production: {
    // 方案一：使用内网穿透
    baseUrl: 'https://xxxx-xx-xx-xx-xx.ngrok-free.app/api',
    
    // 方案二：使用手机热点（需要替换为实际 IP）
    // baseUrl: 'http://192.168.43.100:8080/api',
    
    // 方案三：使用云服务器
    // baseUrl: 'https://your-server.com/api'
  }
}

// 获取当前环境
const getEnv = () => {
  // #ifdef APP-PLUS
  // App 环境，默认使用生产配置
  return 'production'
  // #endif
  
  // #ifdef H5
  return process.env.NODE_ENV || 'development'
  // #endif
  
  return 'development'
}

// 获取配置
export const getConfig = () => {
  const env = getEnv()
  const config = defaultConfig[env] || defaultConfig.development
  
  // 允许从本地存储动态设置（用于测试）
  // #ifdef APP-PLUS
  const customBaseUrl = uni.getStorageSync('API_BASE_URL')
  if (customBaseUrl) {
    return {
      ...config,
      baseUrl: customBaseUrl
    }
  }
  // #endif
  
  return config
}

// 导出 BASE_URL
export const BASE_URL = getConfig().baseUrl

// 导出完整配置
export default getConfig()
```

### 步骤3：修改 api.js 使用配置

修改 `eye-health-platform-uniApp/utils/api.js`：

```javascript
// 导入配置
import { BASE_URL as CONFIG_BASE_URL } from './config.js'

// 使用配置的 BASE_URL
const BASE_URL = CONFIG_BASE_URL || 'http://localhost:8080/api'

// ... 其余代码保持不变
```

### 步骤4：添加设置页面（可选，用于动态修改 API 地址）

创建 `eye-health-platform-uniApp/pages/api-settings/api-settings.vue`：

```vue
<template>
  <view class="container">
    <view class="form-item">
      <text class="label">API 地址</text>
      <input 
        v-model="apiUrl" 
        placeholder="请输入 API 地址，如：https://xxx.ngrok-free.app/api"
        class="input"
      />
    </view>
    <button @click="saveConfig" class="save-btn">保存</button>
    <button @click="resetConfig" class="reset-btn">重置为默认</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getConfig } from '@/utils/config.js'

const apiUrl = ref('')

onMounted(() => {
  const savedUrl = uni.getStorageSync('API_BASE_URL')
  if (savedUrl) {
    apiUrl.value = savedUrl
  } else {
    const config = getConfig()
    apiUrl.value = config.baseUrl
  }
})

const saveConfig = () => {
  if (!apiUrl.value) {
    uni.showToast({
      title: '请输入 API 地址',
      icon: 'none'
    })
    return
  }
  
  uni.setStorageSync('API_BASE_URL', apiUrl.value)
  uni.showToast({
    title: '保存成功，请重启应用',
    icon: 'success'
  })
}

const resetConfig = () => {
  uni.removeStorageSync('API_BASE_URL')
  const config = getConfig()
  apiUrl.value = config.baseUrl
  uni.showToast({
    title: '已重置为默认配置',
    icon: 'success'
  })
}
</script>
```

### 步骤5：使用 HBuilderX 打包 APK

1. **打开项目**
   - 使用 HBuilderX 打开 `eye-health-platform-uniApp` 目录

2. **配置打包信息**
   - 点击 `manifest.json`
   - 配置应用名称、版本号等
   - 配置 Android 打包证书（首次需要生成）

3. **发行 -> 原生 App-云打包**
   - 选择 Android
   - 选择打包类型（测试包或正式包）
   - 点击打包

4. **下载 APK**
   - 打包完成后下载 APK 文件
   - 安装到手机测试

---

## 🔧 完整配置示例

### 1. 创建配置文件

`eye-health-platform-uniApp/utils/config.js`（已在上方提供）

### 2. 修改 api.js

```javascript
// 在 api.js 顶部添加
import { BASE_URL as CONFIG_BASE_URL } from './config.js'

// 替换原来的 BASE_URL
const BASE_URL = CONFIG_BASE_URL || 'http://localhost:8080/api'

// 在请求头中添加 ngrok 跳过警告（如果使用 ngrok）
const header = {
  'Content-Type': 'application/json',
  'ngrok-skip-browser-warning': 'true', // 跳过 ngrok 浏览器警告
  ...options.header
}
```

### 3. 后端 CORS 配置

确保后端允许跨域请求，修改 Spring Boot 配置：

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")  // 生产环境应该限制具体域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

---

## 📝 使用流程

### 方案一：ngrok（推荐）

1. **启动后端服务**
   ```bash
   # 在电脑上启动后端
   cd eye-health-platform
   # 运行后端服务（端口 8080）
   ```

2. **启动 ngrok**
   ```bash
   ngrok http 8080
   # 复制生成的 URL，例如：https://xxxx.ngrok-free.app
   ```

3. **配置前端**
   - 修改 `utils/config.js` 中的 `baseUrl` 为 ngrok URL
   - 或使用设置页面动态设置

4. **打包 APK**
   - 使用 HBuilderX 打包
   - 安装到手机

5. **测试**
   - 手机使用移动数据
   - 打开 App 测试连接

### 方案二：手机热点

1. **开启手机热点**
2. **电脑连接热点**
3. **查看电脑 IP**（`ipconfig`）
4. **配置前端**（使用电脑 IP）
5. **打包测试**

---

## ⚠️ 注意事项

1. **ngrok 免费版限制**
   - 每次重启 URL 会变化
   - 有连接数限制
   - 建议使用付费版或 frp

2. **网络安全**
   - 内网穿透会暴露本地服务到公网
   - 仅用于测试，不要用于生产环境
   - 生产环境应使用 HTTPS

3. **防火墙**
   - 确保电脑防火墙允许 8080 端口
   - 如果使用 frp，确保云服务器防火墙开放相应端口

4. **证书问题**
   - ngrok 使用 HTTPS，证书是有效的
   - 如果使用 HTTP，Android 9+ 需要配置网络安全策略

---

## 🐛 常见问题

### Q1: ngrok URL 每次都不一样？

**解决方案**：
- 使用 ngrok 付费版（固定域名）
- 或使用 frp 自建内网穿透
- 或在 App 中添加设置页面动态配置

### Q2: 连接超时？

**解决方案**：
- 检查后端服务是否运行
- 检查 ngrok 是否正常运行
- 检查网络连接
- 增加请求超时时间

### Q3: CORS 错误？

**解决方案**：
- 检查后端 CORS 配置
- 确保允许所有来源（测试环境）
- 添加 `ngrok-skip-browser-warning` 请求头

### Q4: Android 9+ 无法连接 HTTP？

**解决方案**：
- 使用 HTTPS（ngrok 默认提供）
- 或配置网络安全策略（允许 HTTP）

---

## 📚 参考资源

- [ngrok 官方文档](https://ngrok.com/docs)
- [frp 官方文档](https://gofrp.org/docs/)
- [UniApp 打包文档](https://uniapp.dcloud.net.cn/tutorial/app-pack.html)

---

**推荐方案**：使用 **ngrok**（最简单）或 **frp**（更稳定）





