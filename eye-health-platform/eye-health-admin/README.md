# Eye Health Platform - 管理后台模块

## 模块说明
管理后台模块负责系统管理相关的所有功能，包括：
- 后台管理界面
- 数据统计
- 系统配置
- 用户管理

## 功能特性
- 用户管理
- 商品管理
- 订单管理
- 数据统计
- 系统配置
- 日志管理
- 权限管理

## 目录结构
```
src/main/java/com/eyehealth/admin/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 管理实体
├── dto/             # 管理DTO
├── vo/              # 管理VO
├── statistics/      # 统计功能
└── config/          # 配置管理
```

## API接口
- GET /api/admin/dashboard - 仪表盘数据
- GET /api/admin/users - 用户管理
- GET /api/admin/goods - 商品管理
- GET /api/admin/orders - 订单管理
- GET /api/admin/statistics - 数据统计
- GET /api/admin/logs - 日志管理
