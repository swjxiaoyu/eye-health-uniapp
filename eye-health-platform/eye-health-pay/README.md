# Eye Health Platform - 支付模块

## 模块说明
支付模块负责支付相关的所有功能，包括：
- 支付处理
- 钱包集成
- 支付回调
- 退款处理

## 功能特性
- 多种支付方式
- 钱包支付
- 支付回调处理
- 退款功能
- 支付记录
- 支付状态管理

## 目录结构
```
src/main/java/com/eyehealth/pay/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 支付实体
├── dto/             # 支付DTO
├── vo/              # 支付VO
└── callback/        # 支付回调
```

## API接口
- POST /api/pay/create - 创建支付
- POST /api/pay/callback - 支付回调
- GET /api/pay/{id} - 支付详情
- POST /api/pay/refund - 申请退款
- GET /api/pay/records - 支付记录
