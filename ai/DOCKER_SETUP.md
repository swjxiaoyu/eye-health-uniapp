# Docker 配置指南

## 🚀 快速修复

如果遇到 Docker 镜像拉取失败的问题，请按照以下步骤操作：

### 方法一：配置 Docker 镜像加速器（推荐，适用于中国大陆）

#### Windows 配置步骤

1. **打开 Docker Desktop**
   - 点击设置图标（齿轮）
   - 进入 `Docker Engine` 设置

2. **添加镜像加速器配置**

   在配置 JSON 中添加以下内容：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

3. **应用并重启 Docker Desktop**

4. **验证配置**

```bash
docker info | grep -A 10 "Registry Mirrors"
```

#### Linux 配置步骤

1. **创建或编辑 Docker daemon 配置文件**

```bash
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json <<-'EOF'
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
EOF
```

2. **重启 Docker 服务**

```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
```

### 方法二：使用代理（如果有）

如果你有代理，可以配置 Docker 使用代理：

#### Windows (Docker Desktop)

在 Docker Desktop 设置中：
- `Resources` → `Proxies`
- 配置 HTTP/HTTPS 代理

#### Linux

```bash
sudo mkdir -p /etc/systemd/system/docker.service.d
sudo tee /etc/systemd/system/docker.service.d/http-proxy.conf <<-'EOF'
[Service]
Environment="HTTP_PROXY=http://proxy.example.com:8080"
Environment="HTTPS_PROXY=http://proxy.example.com:8080"
EOF

sudo systemctl daemon-reload
sudo systemctl restart docker
```

### 方法三：手动拉取镜像

如果以上方法都不行，可以尝试手动拉取镜像：

```bash
# 拉取基础镜像
docker pull node:18-alpine
docker pull nginx:alpine
docker pull python:3.9-slim
docker pull maven:3.9-eclipse-temurin-17
docker pull eclipse-temurin:17-jre-alpine
docker pull minio/minio:latest

# 然后再运行 docker-compose
docker-compose up -d
```

## 🔧 验证 Docker 配置

### 测试镜像拉取

```bash
# 测试拉取一个镜像
docker pull alpine:latest
```

### 查看镜像源

```bash
docker info | grep -A 10 "Registry Mirrors"
```

## 📝 常用镜像加速器地址

### 中国大陆镜像源

- **中科大镜像**: `https://docker.mirrors.ustc.edu.cn`
- **网易镜像**: `https://hub-mirror.c.163.com`
- **百度云镜像**: `https://mirror.baidubce.com`
- **阿里云镜像**: 需要登录阿里云获取个人加速地址

### 获取阿里云镜像加速地址

1. 登录 [阿里云容器镜像服务](https://cr.console.aliyun.com/)
2. 进入 `镜像加速器`
3. 复制你的专属加速地址
4. 添加到上面的配置中

## 🐛 常见问题

### 问题 1: "pull access denied"

**原因**: 网络问题或镜像源配置错误

**解决方案**:
1. 检查镜像源配置是否正确
2. 尝试使用不同的镜像源
3. 检查网络连接

### 问题 2: "authorization failed"

**原因**: Docker Hub 认证问题

**解决方案**:
1. 如果使用公共镜像，不需要认证
2. 检查是否误用了私有仓库地址
3. 配置镜像加速器绕过认证问题

### 问题 3: 拉取速度慢

**解决方案**:
1. 配置多个镜像源（Docker 会依次尝试）
2. 使用国内镜像加速器
3. 在非高峰时段拉取镜像

## ✅ 完成配置后

配置完成后，再次运行：

```bash
docker-compose up -d
```

如果仍有问题，请检查：

1. Docker 服务是否正常运行：`docker ps`
2. 网络连接是否正常：`ping docker.io`
3. 查看详细错误信息：`docker-compose up --verbose`


