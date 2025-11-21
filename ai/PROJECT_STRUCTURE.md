# 项目完整结构

## 📁 目录树

```
eye-health-platform/
├── README.md                      # 项目总 README
├── .gitignore                     # Git 忽略配置
├── docker-compose.yml             # Docker Compose 配置
├── PROJECT_STRUCTURE.md           # 项目结构说明（本文档）
│
├── frontend/                      # Vue3 前端应用
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── index.html
│   ├── README.md
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── style.css
│       ├── router/
│       │   └── index.ts
│       ├── views/
│       │   └── Home.vue
│       ├── components/
│       │   └── EyeAnalyzer.vue    # 主分析组件
│       └── services/
│           └── api.ts
│
├── backend/                       # Spring Boot 后端网关
│   ├── pom.xml
│   ├── Dockerfile
│   ├── README.md
│   └── src/main/
│       ├── java/com/eyehealth/backend/
│       │   ├── BackendApplication.java
│       │   ├── config/
│       │   │   ├── WebConfig.java
│       │   │   ├── ApiKeyInterceptor.java
│       │   │   └── InterceptorConfig.java
│       │   ├── controller/
│       │   │   └── AnalysisController.java
│       │   ├── service/
│       │   │   └── AiServiceClient.java
│       │   └── dto/
│       │       └── AnalysisResponse.java
│       └── resources/
│           └── application.yml
│
├── ai_service/                    # FastAPI AI 微服务
│   ├── requirements.txt
│   ├── Dockerfile
│   ├── README.md
│   └── main.py                    # AI 分析主逻辑
│
├── data_labeling/                 # 标注工具链
│   ├── cvat_labels.json          # CVAT 标签配置
│   ├── cvat_annotation_guide.md  # 标注指南（中文）
│   ├── convert_cvat_to_training.py  # 转换脚本
│   └── README.md
│
├── model_training/                # PyTorch 模型训练
│   ├── requirements.txt
│   ├── README.md
│   ├── unet_model.py             # UNet 模型定义
│   ├── dataset.py                # 数据集类
│   ├── train.py                  # 训练脚本
│   ├── eval.py                   # 评估脚本
│   └── predict.py                # 推理脚本
│
├── deploy/                        # 部署配置
│   ├── README.md
│   └── k8s/
│       ├── namespace.yaml
│       ├── frontend-deployment.yaml
│       ├── backend-deployment.yaml
│       ├── ai-service-deployment.yaml
│       └── ingress.yaml
│
└── .github/
    └── workflows/
        └── ci-cd.yml             # GitHub Actions CI/CD
```

## 🚀 快速启动

### 方式一：Docker Compose（推荐）

```bash
# 在项目根目录执行
docker-compose up -d

# 访问服务
# 前端: http://localhost:3000
# 后端: http://localhost:8080
# AI服务: http://localhost:8000
# Swagger: http://localhost:8080/swagger-ui.html
```

### 方式二：本地开发

#### 1. 启动 AI 服务

```bash
cd ai_service
pip install -r requirements.txt
python main.py
```

#### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

#### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

## 📝 关键文件说明

### 前端核心文件

- `frontend/src/components/EyeAnalyzer.vue`: 主分析组件，包含上传、可视化、下载功能
- `frontend/src/services/api.ts`: API 客户端

### 后端核心文件

- `backend/src/main/java/com/eyehealth/backend/controller/AnalysisController.java`: REST API 控制器
- `backend/src/main/java/com/eyehealth/backend/service/AiServiceClient.java`: AI 服务客户端

### AI 服务核心文件

- `ai_service/main.py`: AI 分析主逻辑
  - `extract_keypoints()`: 提取关键点（MediaPipe）
  - `generate_*_mask()`: 生成掩膜（启发式算法）
  - `calculate_*_score()`: 计算评估指标

### 模型训练核心文件

- `model_training/unet_model.py`: UNet 模型架构
- `model_training/train.py`: 训练脚本
- `model_training/predict.py`: 推理脚本（生成与 API 一致的 JSON）

## 🔌 API 接口

### POST /api/v1/analyze

分析眼睛图片

**请求:**
```bash
curl -X POST "http://localhost:8080/api/v1/analyze" \
  -H "X-API-Key: demo-api-key" \
  -F "image=@eye_image.jpg"
```

**响应:**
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

## 📚 模块说明

### 1. Frontend (前端)
- **技术**: Vue3 + TypeScript + Vite
- **功能**: 图片上传、SVG 可视化、结果展示、报告下载
- **运行**: `npm run dev` (端口 3000)

### 2. Backend (后端网关)
- **技术**: Spring Boot 3.x + Java 17
- **功能**: API 网关、鉴权、文件验证、日志
- **运行**: `mvn spring-boot:run` (端口 8080)

### 3. AI Service (AI 微服务)
- **技术**: FastAPI + MediaPipe + OpenCV
- **功能**: 图片分析、关键点提取、掩膜生成、指标计算
- **运行**: `python main.py` (端口 8000)

### 4. Data Labeling (标注工具)
- **工具**: CVAT
- **功能**: 标注配置、转换脚本、标注指南
- **使用**: 参考 `data_labeling/README.md`

### 5. Model Training (模型训练)
- **技术**: PyTorch + UNet
- **功能**: 多通道分割模型训练、评估、推理
- **运行**: `python train.py` (参考 `model_training/README.md`)

### 6. Deploy (部署配置)
- **配置**: Docker Compose + Kubernetes + CI/CD
- **运行**: `docker-compose up` 或 K8s 部署

## 🔧 配置说明

### 环境变量

#### 前端
- `VITE_API_BASE_URL`: API 基础 URL
- `VITE_API_KEY`: API 密钥

#### 后端
- `API_KEY`: API 密钥（默认: demo-api-key）
- `AI_SERVICE_URL`: AI 服务地址

#### AI 服务
- `API_KEY`: API 密钥（默认: demo-api-key）
- `LOG_LEVEL`: 日志级别

## ⚠️ 重要提示

1. **当前使用启发式算法生成掩膜**，生产环境应替换为训练好的深度学习模型
2. **API Key 默认值仅用于开发**，生产环境必须修改
3. **所有分析结果仅供参考，非医疗诊断**

## 🔄 后续优化方向

### AI 服务
- [ ] 集成训练好的 UNet 模型
- [ ] 改进评估指标计算算法
- [ ] 支持批量分析

### 后端
- [ ] 添加 Redis 缓存
- [ ] 添加请求限流
- [ ] 添加分布式追踪

### 前端
- [ ] 改进 SVG 可视化算法
- [ ] 添加更多交互功能
- [ ] 支持离线模式

### 部署
- [ ] 添加 Horizontal Pod Autoscaler
- [ ] 配置 Service Mesh
- [ ] 添加监控和告警

## 📖 文档索引

- [项目总 README](README.md)
- [前端 README](frontend/README.md)
- [后端 README](backend/README.md)
- [AI 服务 README](ai_service/README.md)
- [标注工具 README](data_labeling/README.md)
- [模型训练 README](model_training/README.md)
- [部署 README](deploy/README.md)


