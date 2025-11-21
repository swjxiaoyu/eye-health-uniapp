# 后端网关 (Eye Health Backend)

## 📋 简介

Spring Boot 后端网关服务，提供 API 接口、文件上传、鉴权、日志记录等功能，代理转发请求到 AI 微服务。

## 🛠️ 技术栈

- Spring Boot 3.1.5+
- Java 17
- Spring Doc (Swagger)
- Lombok
- Maven

## 🚀 快速开始

### 本地开发

```bash
# 使用 Maven 运行
mvn spring-boot:run

# 或构建后运行
mvn clean package
java -jar target/backend-1.0.0.jar
```

访问：
- API: http://localhost:8080/api/v1/analyze
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

### Docker 运行

```bash
docker build -t eye-health-backend .
docker run -p 8080:8080 \
  -e API_KEY=your-api-key \
  -e AI_SERVICE_URL=http://ai-service:8000 \
  eye-health-backend
```

## 📁 项目结构

```
backend/
├── src/main/java/com/eyehealth/backend/
│   ├── config/          # 配置类
│   │   ├── WebConfig.java
│   │   ├── ApiKeyInterceptor.java
│   │   └── InterceptorConfig.java
│   ├── controller/      # REST 控制器
│   │   └── AnalysisController.java
│   ├── service/          # 业务服务
│   │   └── AiServiceClient.java
│   ├── dto/              # 数据传输对象
│   │   └── AnalysisResponse.java
│   └── BackendApplication.java
├── src/main/resources/
│   └── application.yml
├── pom.xml
└── Dockerfile
```

## 🔌 API 接口

### POST /api/v1/analyze

分析眼睛图片

**请求：**
- Headers: `X-API-Key: your-api-key`
- Content-Type: `multipart/form-data`
- Body: `image` (文件)

**响应：**
```json
{
  "image_id": "uuid",
  "keypoints": {...},
  "masks": {...},
  "metrics": {...},
  "recommendations": [...],
  "warnings": [...]
}
```

### GET /api/v1/health

健康检查

**响应：**
```json
{
  "status": "healthy",
  "service": "backend"
}
```

## ⚙️ 配置

在 `application.yml` 或环境变量中配置：

- `app.api.key`: API 密钥（默认: demo-api-key）
- `app.ai-service.url`: AI 服务地址（默认: http://ai-service:8000）
- `server.port`: 服务端口（默认: 8080）

环境变量：
- `API_KEY`: API 密钥
- `AI_SERVICE_URL`: AI 服务地址

## 📝 功能说明

### 1. API Key 鉴权

通过 `X-API-Key` Header 进行鉴权，默认密钥为 `demo-api-key`。

### 2. 文件上传验证

- 文件大小限制：10MB
- 文件类型验证：仅接受图片格式

### 3. AI 服务代理

将请求转发到 AI 微服务，并返回分析结果。

### 4. Swagger 文档

访问 `/swagger-ui.html` 查看 API 文档。

## 🔧 开发说明

### 添加新接口

1. 在 `controller` 包中创建控制器
2. 使用 `@RestController` 和 `@RequestMapping` 注解
3. 添加 Swagger 注解（`@Operation`, `@Tag`）

### 配置 CORS

在 `WebConfig.java` 中配置跨域策略。

## 🐛 故障排除

- 如果 AI 服务连接失败，检查 `AI_SERVICE_URL` 配置
- 确保 API Key 配置正确
- 检查日志输出

## 🔄 后续优化

- [ ] 添加 Redis 缓存
- [ ] 添加请求限流
- [ ] 添加请求日志记录
- [ ] 添加分布式追踪
- [ ] 添加监控指标


