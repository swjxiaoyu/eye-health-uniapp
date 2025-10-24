# Eye Health Platform - 溯源模块

## 模块说明
溯源模块负责产品溯源相关的所有功能，包括：
- 产品溯源信息
- 区块链验证
- 二维码扫描
- 供应链追踪

## 功能特性
- 产品溯源信息查询
- 区块链数据验证
- 二维码扫描识别
- 供应链全程追踪
- 防伪验证
- 溯源记录管理

## 目录结构
```
src/main/java/com/eyehealth/trace/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 溯源实体
├── dto/             # 溯源DTO
├── vo/              # 溯源VO
├── blockchain/      # 区块链功能
└── qrcode/          # 二维码功能
```

## API接口
- GET /api/trace/{code} - 产品溯源查询
- POST /api/trace/scan - 二维码扫描
- GET /api/trace/verify - 防伪验证
- GET /api/trace/supply-chain - 供应链追踪
- POST /api/trace/record - 溯源记录
