# AI 微服务 (Eye Health AI Service)

## 📋 简介

基于 FastAPI + MediaPipe 的 AI 微服务，用于分析眼部图片，提取关键点、生成掩膜、计算评估指标并提供建议。

## 🛠️ 技术栈

- FastAPI 0.104+
- MediaPipe 0.10+
- OpenCV 4.8+
- PIL/Pillow
- NumPy

## 🚀 快速开始

### 本地开发

```bash
# 安装依赖
pip install -r requirements.txt

# 运行服务
python main.py

# 或使用 uvicorn
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

访问 http://localhost:8000/docs 查看 Swagger 文档

### Docker 运行

```bash
docker build -t eye-health-ai .
docker run -p 8000:8000 -e API_KEY=your-api-key eye-health-ai
```

## 📁 项目结构

```
ai_service/
├── main.py              # FastAPI 应用主文件
├── requirements.txt     # Python 依赖
├── Dockerfile           # Docker 镜像构建
└── README.md            # 本文档
```

## 🔌 API 接口

### POST /api/v1/analyze

分析眼睛图片

**请求：**
- Content-Type: multipart/form-data
- Headers: `X-API-Key: your-api-key`
- Body: `image` (文件)

**响应：**
```json
{
  "image_id": "uuid",
  "keypoints": {
    "left_eye": [[x, y], ...],
    "right_eye": [[x, y], ...]
  },
  "masks": {
    "dark_circle": "data:image/png;base64,...",
    "eye_bag": "data:image/png;base64,...",
    "conjunctiva": "data:image/png;base64,..."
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
      "text": "建议保证充足睡眠..."
    }
  ],
  "warnings": ["This is NOT a medical diagnosis."]
}
```

### GET /health

健康检查

## 📝 功能说明

### 1. 关键点提取

使用 MediaPipe Face Mesh 模型提取眼部 468 个关键点中的眼部区域点。

### 2. 掩膜生成（启发式算法）

- **黑眼圈掩膜**：基于关键点生成椭圆形区域（向下扩展）
- **眼袋掩膜**：基于下眼睑区域生成
- **结膜掩膜**：基于眼球内部区域生成

> ⚠️ 注意：当前使用启发式算法生成示意掩膜。生产环境应使用训练好的深度学习模型。

### 3. 评估指标

- **dark_circle_score**: 基于亮度计算（越低越暗，评分越高）
- **eye_bag_score**: 当前为固定值（后续应基于图像分析）
- **conjunctiva_red_ratio**: 基于 HSV 色彩空间的红色比例

### 4. 建议生成

根据评估指标自动生成个性化建议。

## 🔧 配置

通过环境变量配置：

- `API_KEY`: API 密钥（默认: demo-api-key）
- `LOG_LEVEL`: 日志级别（默认: INFO）

## 🐛 故障排除

- 如果 MediaPipe 检测失败，会返回示例关键点
- 确保图片格式为 JPG/PNG
- 检查 API Key 是否正确

## 🔄 后续优化

- [ ] 集成训练好的 UNet 分割模型
- [ ] 改进评估指标计算算法
- [ ] 添加更多眼部特征检测
- [ ] 支持批量分析
- [ ] 添加缓存机制


