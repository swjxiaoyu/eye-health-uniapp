# Eye Health Platform - 项目总览

## 🎯 项目简介
全球去中心化眼健康平台是一个基于Spring Boot的模块化单体应用，集成了区块链技术、AI智能推荐、健康档案管理等功能。

## 🏗️ 项目架构

### 模块结构
```
eye-health-platform/
├── eye-health-common/         # 公共模块
├── eye-health-user/           # 用户模块
├── eye-health-auth/           # 认证授权模块
├── eye-health-goods/          # 商品模块
├── eye-health-order/          # 订单模块
├── eye-health-pay/            # 支付模块
├── eye-health-health/         # 健康档案模块
├── eye-health-ai/             # AI智能推荐模块
├── eye-health-trace/          # 产品溯源模块
├── eye-health-wallet/         # 钱包模块
├── eye-health-notification/   # 通知模块
├── eye-health-admin/          # 管理后台模块
└── eye-health-startup/         # 启动模块
```

## 🛠️ 技术栈

### 后端技术
- **框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0.27
- **ORM**: MyBatis Plus 3.5.4
- **缓存**: Redis
- **安全**: Spring Security + JWT
- **工具**: Hutool 5.8.22
- **区块链**: Web3j 4.9.8

### 开发环境
- **JDK**: 17
- **Maven**: 3.6+
- **IDE**: IntelliJ IDEA / Eclipse

## 📋 模块功能

| 模块 | 功能描述 | 主要特性 |
|------|---------|---------|
| **common** | 公共模块 | 工具类、实体类、配置类、异常处理 |
| **user** | 用户模块 | 用户注册、登录、个人信息管理 |
| **auth** | 认证模块 | JWT认证、权限控制、安全配置 |
| **goods** | 商品模块 | 商品管理、分类管理、搜索筛选 |
| **order** | 订单模块 | 订单管理、购物车、物流跟踪 |
| **pay** | 支付模块 | 支付处理、钱包集成、退款 |
| **health** | 健康模块 | 健康档案、视力检测、数据分析 |
| **ai** | AI模块 | 智能对话、个性化推荐、健康分析 |
| **trace** | 溯源模块 | 产品溯源、区块链验证、二维码扫描 |
| **wallet** | 钱包模块 | 区块链钱包、代币管理、挖矿 |
| **notification** | 通知模块 | 消息推送、邮件通知、站内消息 |
| **admin** | 管理模块 | 后台管理、数据统计、系统配置 |
| **startup** | 启动模块 | 应用启动、全局配置、模块整合 |

## 🚀 快速开始

### 环境准备
1. 安装JDK 17
2. 安装MySQL 8.0.27
3. 安装Redis
4. 安装Maven 3.6+

### 数据库配置
```sql
-- 创建数据库
CREATE DATABASE eye_health_platform_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE eye_health_platform_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 配置文件
修改 `eye-health-startup/src/main/resources/application-dev.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/eye_health_platform_dev?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

### 启动应用
```bash
# 进入项目根目录
cd eye-health-platform

# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run -pl eye-health-startup
```

## 📁 目录结构说明

### 公共模块 (eye-health-common)
```
src/main/java/com/eyehealth/common/
├── config/          # 配置类
├── entity/          # 基础实体类
├── dto/             # 数据传输对象
├── vo/              # 视图对象
├── utils/           # 工具类
├── constant/         # 常量
├── exception/        # 异常类
└── enums/           # 枚举类
```

### 业务模块 (以用户模块为例)
```
src/main/java/com/eyehealth/user/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 实体类
├── dto/             # DTO
└── vo/              # VO
```

## 🔧 开发规范

### 包命名规范
- 所有包名使用小写字母
- 使用点号分隔层级
- 包名要有意义，体现功能

### 类命名规范
- 类名使用PascalCase
- 接口以I开头或Service结尾
- 实体类以Entity结尾
- DTO以DTO结尾
- VO以VO结尾

### 方法命名规范
- 方法名使用camelCase
- 查询方法以get/find开头
- 保存方法以save/create开头
- 更新方法以update开头
- 删除方法以delete/remove开头

## 📊 数据库设计

### 核心表结构
- **用户表**: user_info
- **商品表**: goods_info
- **订单表**: order_info
- **健康档案表**: health_profile
- **钱包表**: wallet_info
- **溯源表**: trace_info

## 🔐 安全设计

### 认证机制
- JWT Token认证
- 密码BCrypt加密
- 权限注解支持
- 跨域配置

### 数据安全
- 敏感数据加密存储
- SQL注入防护
- XSS攻击防护
- CSRF防护

## 📈 性能优化

### 缓存策略
- Redis缓存热点数据
- 本地缓存配置信息
- 数据库查询优化

### 数据库优化
- 索引优化
- 分页查询
- 连接池配置

## 🧪 测试策略

### 单元测试
- Service层测试
- Controller层测试
- 工具类测试

### 集成测试
- 数据库集成测试
- API接口测试
- 业务流程测试

## 📝 开发计划

### 第一阶段 (1-2周)
- [x] 项目架构搭建
- [x] 基础模块创建
- [ ] 数据库设计
- [ ] 基础功能开发

### 第二阶段 (3-4周)
- [ ] 核心业务功能
- [ ] AI功能集成
- [ ] 区块链功能
- [ ] 前端界面

### 第三阶段 (5-6周)
- [ ] 系统测试
- [ ] 性能优化
- [ ] 部署上线
- [ ] 文档完善

## 🤝 贡献指南

### 代码提交规范
- 提交信息要清晰明确
- 使用英文描述
- 遵循Git Flow工作流

### 代码审查
- 所有代码需要经过审查
- 遵循代码规范
- 确保测试覆盖率

## 📞 联系方式

- **项目负责人**: EyeHealth Team
- **邮箱**: team@eyehealth.com
- **GitHub**: https://github.com/eyehealth/platform

---

**注意**: 这是一个开发中的项目，请根据实际需求调整配置和功能。
