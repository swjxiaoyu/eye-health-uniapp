# Eye Health Platform - 订单模块

## 模块说明
订单模块负责订单相关的所有功能，包括：
- 订单创建和管理
- 购物车功能
- 订单状态跟踪
- 物流管理

## 功能特性
- 购物车管理
- 订单创建
- 订单状态管理
- 订单查询
- 物流跟踪
- 订单评价

## 目录结构
```
src/main/java/com/eyehealth/order/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 订单实体
├── dto/             # 订单DTO
└── vo/              # 订单VO
```

## API接口
- GET /api/order/cart - 购物车列表
- POST /api/order/cart - 添加到购物车
- PUT /api/order/cart/{id} - 更新购物车
- DELETE /api/order/cart/{id} - 删除购物车项
- POST /api/order/create - 创建订单
- GET /api/order/list - 订单列表
- GET /api/order/{id} - 订单详情
- PUT /api/order/{id}/status - 更新订单状态
