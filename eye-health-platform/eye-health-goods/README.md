# Eye Health Platform - 商品模块

## 模块说明
商品模块负责商品相关的所有功能，包括：
- 商品信息管理
- 商品分类管理
- 商品搜索
- 商品评价

## 功能特性
- 商品CRUD操作
- 商品分类管理
- 商品搜索和筛选
- 商品图片管理
- 商品库存管理
- 商品评价系统

## 目录结构
```
src/main/java/com/eyehealth/goods/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 商品实体
├── dto/             # 商品DTO
└── vo/              # 商品VO
```

## API接口
- GET /api/goods/list - 商品列表
- GET /api/goods/{id} - 商品详情
- POST /api/goods - 添加商品
- PUT /api/goods/{id} - 更新商品
- DELETE /api/goods/{id} - 删除商品
- GET /api/goods/categories - 商品分类
- GET /api/goods/search - 商品搜索
