# Docker 镜像加速器配置指南

## 问题说明

如果遇到 Docker 镜像拉取失败（如 `pull access denied` 或 `authorization failed`），通常是网络问题。在中国大陆，需要配置 Docker 镜像加速器。

## Windows 配置步骤

### 方法一：通过 Docker Desktop 配置（推荐）

1. **打开 Docker Desktop**
   - 点击系统托盘中的 Docker 图标
   - 选择 `Settings`（设置）

2. **进入 Docker Engine 设置**
   - 在左侧菜单选择 `Docker Engine`

3. **添加镜像加速器配置**

   在 JSON 配置中添加以下内容：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

4. **应用并重启**
   - 点击 `Apply & Restart` 按钮
   - 等待 Docker 重启完成

5. **验证配置**

   打开 PowerShell 或 CMD，运行：

```bash
docker info | findstr "Registry Mirrors"
```

   如果看到镜像源地址，说明配置成功。

### 方法二：手动编辑配置文件

1. **找到 Docker 配置文件**
   - 路径：`%USERPROFILE%\.docker\daemon.json`
   - 如果文件不存在，请创建它

2. **编辑配置文件**

   使用文本编辑器打开 `daemon.json`，添加以下内容：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

3. **重启 Docker Desktop**
   - 完全退出 Docker Desktop
   - 重新启动 Docker Desktop

## 常用镜像加速器地址

### 中国大陆镜像源

- **中科大镜像**: `https://docker.mirrors.ustc.edu.cn`
- **网易镜像**: `https://hub-mirror.c.163.com`
- **百度云镜像**: `https://mirror.baidubce.com`
- **阿里云镜像**: 需要登录阿里云获取个人加速地址

### 获取阿里云镜像加速地址

1. 登录 [阿里云容器镜像服务](https://cr.console.aliyun.com/)
2. 进入 `镜像加速器` 页面
3. 复制你的专属加速地址
4. 添加到上面的配置中

## 验证配置

### 测试镜像拉取

```bash
# 测试拉取一个镜像
docker pull alpine:latest
```

如果能够成功拉取，说明配置生效。

### 查看镜像源

```bash
docker info | findstr "Registry Mirrors"
```

## 配置完成后

配置完成后，再次运行启动脚本：

```bash
启动所有服务.bat
```

或者：

```bash
cd ai
docker-compose up -d
```

## 常见问题

### Q1: 配置后仍然无法拉取镜像？

**解决方案：**
1. 确认 Docker Desktop 已完全重启
2. 检查配置文件格式是否正确（JSON 格式）
3. 尝试使用不同的镜像源
4. 检查网络连接

### Q2: 如何临时使用代理？

如果有代理，可以在 Docker Desktop 设置中配置：
- `Settings` → `Resources` → `Proxies`
- 配置 HTTP/HTTPS 代理

### Q3: 不想使用 Docker，有其他方式吗？

**可以：**
1. 使用 `启动所有服务-跳过Docker.bat` 脚本
2. 手动启动各个服务：
   - Redis: 使用 Docker 或本地安装
   - 后端: `mvn spring-boot:run`
   - 前端: `npm run dev`
   - AI服务: `python main.py`

## 推荐方案

**如果 Docker 镜像拉取困难：**
👉 使用 `启动所有服务-跳过Docker.bat` 脚本，跳过 Docker 服务，直接运行本地服务。

**如果需要完整的 Docker 环境：**
👉 配置 Docker 镜像加速器，然后使用 `启动所有服务.bat` 脚本。

