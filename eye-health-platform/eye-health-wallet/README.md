# Eye Health Platform - 钱包模块

## 模块说明
钱包模块负责区块链钱包相关的所有功能，包括：
- 钱包管理
- 代币管理
- 交易记录
- 挖矿功能

## 功能特性
- 钱包创建和管理
- 代币余额查询
- 代币转账
- 交易记录
- 挖矿功能
- 质押功能

## 目录结构
```
src/main/java/com/eyehealth/wallet/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 钱包实体
├── dto/             # 钱包DTO
├── vo/              # 钱包VO
├── blockchain/      # 区块链功能
└── mining/          # 挖矿功能
```

## API接口
- GET /api/wallet/balance - 钱包余额
- POST /api/wallet/transfer - 代币转账
- GET /api/wallet/transactions - 交易记录
- POST /api/wallet/mining - 开始挖矿
- POST /api/wallet/staking - 质押代币
- GET /api/wallet/rewards - 挖矿奖励
