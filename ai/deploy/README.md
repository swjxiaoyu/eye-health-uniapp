# 部署配置 (Deployment)

## 📋 简介

提供 Docker Compose 和 Kubernetes 部署配置，以及 GitHub Actions CI/CD 流水线。

## 🏗️ 项目结构

```
deploy/
├── k8s/                    # Kubernetes 配置
│   ├── namespace.yaml
│   ├── frontend-deployment.yaml
│   ├── backend-deployment.yaml
│   ├── ai-service-deployment.yaml
│   └── ingress.yaml
└── README.md
```

## 🚀 Docker Compose 部署

### 快速开始

在项目根目录执行：

```bash
docker-compose up -d
```

### 服务访问

- 前端: http://localhost:3000
- 后端: http://localhost:8080
- AI服务: http://localhost:8000
- MinIO控制台: http://localhost:9001 (admin/minioadmin)

### 停止服务

```bash
docker-compose down
```

### 查看日志

```bash
docker-compose logs -f [service_name]
```

## ☸️ Kubernetes 部署

### 前置要求

- Kubernetes 集群（1.20+）
- kubectl 配置
- Ingress Controller（如 Nginx Ingress）

### 部署步骤

1. **创建命名空间**

```bash
kubectl apply -f deploy/k8s/namespace.yaml
```

2. **部署 AI 服务**

```bash
kubectl apply -f deploy/k8s/ai-service-deployment.yaml
```

3. **部署后端**

```bash
kubectl apply -f deploy/k8s/backend-deployment.yaml
```

4. **部署前端**

```bash
kubectl apply -f deploy/k8s/frontend-deployment.yaml
```

5. **配置 Ingress**

```bash
kubectl apply -f deploy/k8s/ingress.yaml
```

### 更新镜像

```bash
# 更新 AI 服务
kubectl set image deployment/ai-service ai-service=ghcr.io/your-org/eye-health-ai:latest -n eye-health

# 更新后端
kubectl set image deployment/backend backend=ghcr.io/your-org/eye-health-backend:latest -n eye-health

# 更新前端
kubectl set image deployment/frontend frontend=ghcr.io/your-org/eye-health-frontend:latest -n eye-health
```

### 扩缩容

```bash
# 扩展 AI 服务副本数
kubectl scale deployment/ai-service --replicas=3 -n eye-health

# 查看副本状态
kubectl get pods -n eye-health
```

### 查看日志

```bash
# 查看 AI 服务日志
kubectl logs -f deployment/ai-service -n eye-health

# 查看所有服务日志
kubectl logs -f -l app=frontend -n eye-health
```

### 健康检查

```bash
# 检查服务状态
kubectl get pods -n eye-health

# 检查服务端点
kubectl get endpoints -n eye-health
```

## 🔄 CI/CD 流水线

### GitHub Actions

CI/CD 流水线配置在 `.github/workflows/ci-cd.yml`，包括：

1. **构建阶段**
   - 构建前端 Docker 镜像
   - 构建后端 Docker 镜像
   - 构建 AI 服务 Docker 镜像

2. **测试阶段**
   - 启动 Docker Compose 环境
   - 执行集成测试（健康检查和 API 测试）

3. **部署阶段**
   - 推送到 GitHub Container Registry
   - 自动部署到 Kubernetes（可选）

### 触发条件

- Push 到 `main` 或 `develop` 分支
- Pull Request 到 `main` 分支

### 手动触发

在 GitHub Actions 页面可以手动触发工作流。

## 🔒 安全配置

### 密钥管理

在 Kubernetes 中使用 Secret 存储敏感信息：

```bash
# 创建 Secret
kubectl create secret generic backend-secrets \
  --from-literal=api-key=your-api-key \
  -n eye-health
```

### API Key 配置

在生产环境中，建议使用环境变量或密钥管理服务（如 AWS Secrets Manager、Azure Key Vault）。

## 📊 监控

### 健康检查

- AI 服务: `/health`
- 后端: `/actuator/health`

### 日志收集

建议使用日志收集工具（如 ELK Stack、Loki）集中收集日志。

### 监控指标

可以使用 Prometheus + Grafana 监控服务指标。

## 🔧 故障排除

### Docker Compose

- 检查端口是否被占用
- 查看服务日志
- 验证环境变量配置

### Kubernetes

- 检查 Pod 状态: `kubectl get pods -n eye-health`
- 查看事件: `kubectl get events -n eye-health`
- 检查资源配置: `kubectl describe pod <pod-name> -n eye-health`

## 🔄 后续优化

- [ ] 添加 Horizontal Pod Autoscaler (HPA)
- [ ] 配置 Pod Disruption Budget (PDB)
- [ ] 添加 Network Policies
- [ ] 配置 Service Mesh (Istio/Linkerd)
- [ ] 添加监控和告警
- [ ] 实现蓝绿部署
- [ ] 添加回滚机制


