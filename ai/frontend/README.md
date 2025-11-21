# 前端应用 (Eye Health Frontend)

## 📋 简介

Vue3 + TypeScript 前端应用，提供图片上传、AI 分析结果可视化（SVG 线条模型）、对比展示和报告下载功能。

## 🛠️ 技术栈

- Vue 3.4+
- TypeScript
- Vite
- Vue Router
- Pinia
- Axios

## 🚀 快速开始

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
npm run dev
```

访问 http://localhost:3000

### 构建生产版本

```bash
npm run build
```

### Docker 运行

```bash
docker build -t eye-health-frontend .
docker run -p 3000:3000 eye-health-frontend
```

## 📁 项目结构

```
frontend/
├── src/
│   ├── components/      # Vue 组件
│   │   └── EyeAnalyzer.vue  # 主分析组件
│   ├── views/           # 页面视图
│   ├── services/        # API 服务
│   ├── router/          # 路由配置
│   └── main.ts          # 入口文件
├── public/              # 静态资源
├── index.html
├── vite.config.ts
├── tsconfig.json
└── package.json
```

## 🔌 API 配置

在 `.env` 文件中配置 API 地址：

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_API_KEY=your-api-key
```

## 📝 功能特性

- ✅ 图片上传/拍照
- ✅ AI 分析结果可视化（SVG 线条模型）
- ✅ 原图/结果对比滑动器
- ✅ 评估指标展示
- ✅ 建议列表
- ✅ 报告下载

## 🔧 开发说明

### 组件说明

- `EyeAnalyzer.vue`: 主分析组件，包含上传、展示、下载等功能
- SVG 线条模型通过 `<svg>` 标签叠加在原图上展示
- 关键点和掩膜轮廓使用 SVG path 和 circle 绘制

### 自定义配置

修改 `vite.config.ts` 可以调整开发服务器端口和代理设置。

## 🐛 故障排除

- 如果 API 请求失败，检查后端服务是否启动
- 确保 API Key 配置正确
- 检查浏览器控制台的错误信息


