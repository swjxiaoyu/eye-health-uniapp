# Eye Health Platform - 认证授权模块

## 模块说明
认证授权模块负责系统的安全认证和权限控制，包括：
- JWT Token生成和验证
- 用户认证
- 权限控制
- 安全配置

## 功能特性
- JWT Token管理
- 用户登录认证
- 权限拦截
- 安全配置
- 密码加密
- 会话管理

## 目录结构
```
src/main/java/com/eyehealth/auth/
├── config/          # 安全配置
├── filter/           # 认证过滤器
├── service/          # 认证服务
├── util/             # 认证工具
└── handler/          # 认证处理器
```

## 安全特性
- JWT Token认证
- 密码BCrypt加密
- 权限注解支持
- 跨域配置
- 异常处理
