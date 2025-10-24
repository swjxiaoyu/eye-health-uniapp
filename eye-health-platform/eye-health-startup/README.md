# Eye Health Platform - 启动模块

## 模块说明
启动模块是整个应用的入口点，负责：
- 应用启动
- 全局配置
- 模块整合
- 环境配置

## 功能特性
- Spring Boot应用启动
- 多环境配置支持
- 模块依赖管理
- 全局异常处理
- 跨域配置
- 日志配置

## 目录结构
```
src/main/java/com/eyehealth/
└── EyeHealthApplication.java  # 主启动类

src/main/resources/
├── application.yml              # 主配置文件
├── application-dev.yml         # 开发环境配置
├── application-prod.yml        # 生产环境配置
└── logback-spring.xml          # 日志配置
```

## 环境配置
- **开发环境**: application-dev.yml
- **生产环境**: application-prod.yml
- **测试环境**: application-test.yml

## 启动方式
```bash
# 开发环境启动
java -jar eye-health-startup.jar --spring.profiles.active=dev

# 生产环境启动
java -jar eye-health-startup.jar --spring.profiles.active=prod
```
