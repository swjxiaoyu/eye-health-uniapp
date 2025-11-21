# 全球去中心化眼健康平台 (Global Decentralized Eye Health Platform)

## 📋 项目简介

这是一个 MVP 项目，通过 AI 分析用户上传的眼睛图片，识别异常特征（黑眼圈、眼袋、红血丝等），并以 SVG 线条模型的形式可视化展示结果。

**⚠️ 重要提示**：本平台提供的分析结果仅供参考，非医疗诊断。

## 🏗️ 项目结构

```
eye-health-platform/
├── frontend/           # Vue3 + TypeScript 前端应用
├── backend/            # Spring Boot 后端网关
├── ai_service/         # Python FastAPI AI 微服务
├── data_labeling/      # CVAT 标注工具链配置
├── model_training/     # PyTorch UNet 训练脚本
└── deploy/             # Docker Compose + K8s 部署配置
```

## 🚀 快速开始

### 前置要求

- Docker & Docker Compose
- Node.js 18+ (本地开发前端时)
- Python 3.9+ (本地开发 AI 服务时)
- JDK 17+ (本地开发后端时)

### 一键启动（推荐）

```bash
# 克隆项目后，在项目根目录执行
docker-compose up -d

# 访问服务
# 前端: http://localhost:3000
# 后端API: http://localhost:8080
# AI服务: http://localhost:8000
# Swagger文档: http://localhost:8080/swagger-ui.html
```

### 本地开发模式

详细步骤请参考各模块的 README：

- [前端开发指南](frontend/README.md)
- [后端开发指南](backend/README.md)
- [AI服务开发指南](ai_service/README.md)

## 📚 模块说明

### 1. Frontend (前端)
- 技术栈：Vue3 + TypeScript + Vite
- 功能：拍照/上传、结果可视化（SVG线条模型）、对比展示、报告下载

### 2. Backend (后端网关)
- 技术栈：Spring Boot 3.x
- 功能：API 网关、文件上传、鉴权、日志记录

### 3. AI Service (AI微服务)
- 技术栈：FastAPI + MediaPipe
- 功能：图片分析、关键点提取、掩膜生成、置信度计算

### 4. Data Labeling (标注工具链)
- 工具：CVAT
- 功能：标注配置、转换脚本、标注指南

### 5. Model Training (模型训练)
- 技术栈：PyTorch + UNet
- 功能：多通道分割模型训练、评估、推理

### 6. Deploy (部署配置)
- Docker Compose：本地开发环境
- Kubernetes：生产环境
- GitHub Actions：CI/CD 流水线

## 🔌 API 示例

### 分析图片接口

```bash
curl -X POST "http://localhost:8080/api/v1/analyze" \
  -H "X-API-Key: your-api-key" \
  -F "image=@path/to/eye_image.jpg"
```

### 响应示例

```json
{
  "image_id": "uuid-here",
  "keypoints": {
    "left_eye": [[100, 200], [150, 200], ...],
    "right_eye": [[300, 200], [350, 200], ...]
  },
  "masks": {
    "dark_circle": "data:image/png;base64,iVBORw0KG...",
    "eye_bag": "data:image/png;base64,iVBORw0KG...",
    "conjunctiva": "data:image/png;base64,iVBORw0KG..."
  },
  "metrics": {
    "dark_circle_score": 0.82,
    "eye_bag_score": 0.65,
    "conjunctiva_red_ratio": 0.15
  },
  "recommendations": [
    {
      "code": "rest_sleep",
      "score": 0.8,
      "text": "建议保证充足睡眠，减少熬夜。"
    }
  ],
  "warnings": ["This is NOT a medical diagnosis."]
}
```

## 🔒 安全性

- API Key 鉴权机制
- 文件大小限制（建议 10MB 以内）
- 输入验证与错误处理
- CORS 配置

## 📝 许可证

MIT License

## 🤝 贡献

欢迎提交 Issue 和 Pull Request。

## 📧 联系方式

如有问题，请创建 Issue。


