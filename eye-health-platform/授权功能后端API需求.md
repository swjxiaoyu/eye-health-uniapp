# 授权功能后端API需求

## 📋 需要的API接口

根据前端实现，需要后端提供以下接口：

### 1. 添加区块链数据授权

**接口**: `POST /health/blockchain/authorization`

**请求参数**:
```json
{
  "ownerWalletAddress": "0x2a1a0f3E9FE021b7C838c3B66f5588c22165b8F9",
  "authorizedAddress": "0x1234567890123456789012345678901234567890",
  "authorizationType": "health_data",
  "duration": 604800,
  "expireTime": "2025-02-03T12:00:00.000Z",
  "transactionHash": "0xc79894770db655d59a8ff3050f85ee5189b501d2c218d71c19a40bc6125bcd30",
  "blockNumber": 12345678,
  "status": 1
}
```

**响应**:
```json
{
  "code": 200,
  "message": "授权记录保存成功",
  "data": {
    "id": 1,
    "ownerId": 1,
    "ownerWalletAddress": "0x2a1a0f3E9FE021b7C838c3B66f5588c22165b8F9",
    "authorizedAddress": "0x1234567890123456789012345678901234567890",
    "authorizationType": "health_data",
    "duration": 604800,
    "expireTime": "2025-02-03T12:00:00.000Z",
    "status": 1,
    "createdTime": "2025-01-27T12:00:00.000Z"
  }
}
```

---

### 2. 获取用户的授权列表

**接口**: `GET /health/blockchain/authorizations`

**请求参数**: 无（从JWT中获取用户ID）

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "ownerWalletAddress": "0x2a1a0f3E9FE021b7C838c3B66f5588c22165b8F9",
      "authorizedAddress": "0x1234567890123456789012345678901234567890",
      "authorizationType": "health_data",
      "duration": 604800,
      "expireTime": "2025-02-03T12:00:00.000Z",
      "status": 1,
      "transactionHash": "0xc79894770db655d59a8ff3050f85ee5189b501d2c218d71c19a40bc6125bcd30",
      "blockNumber": 12345678,
      "createdTime": "2025-01-27T12:00:00.000Z"
    }
  ]
}
```

---

### 3. 撤销授权

**接口**: `POST /health/blockchain/authorization/revoke`

**请求参数**:
```json
{
  "authorizedAddress": "0x1234567890123456789012345678901234567890",
  "transactionHash": "0xabc123..."
}
```

**响应**:
```json
{
  "code": 200,
  "message": "授权已撤销",
  "data": null
}
```

---

## 🗄️ 数据库表

需要使用之前创建的 `blockchain_data_authorization` 表：

```sql
CREATE TABLE blockchain_data_authorization (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    authorized_address VARCHAR(42) NOT NULL,
    authorization_type VARCHAR(20) DEFAULT 'health_data',
    duration INT DEFAULT 604800,
    expire_time DATETIME,
    status TINYINT DEFAULT 1,
    transaction_hash VARCHAR(66),
    block_number BIGINT,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (owner_id) REFERENCES user_info(id),
    INDEX idx_owner_id (owner_id),
    INDEX idx_authorized_address (authorized_address),
    INDEX idx_status (status),
    INDEX idx_expire_time (expire_time)
);
```

---

## 📝 需要实现的后端代码

### 1. 实体类（已创建）

- `BlockchainDataAuthorization.java` ✅ 已创建

### 2. 需要创建的实体类字段

需要在 `BlockchainDataAuthorization` 中添加：
```java
private String transactionHash; // 交易哈希
private Long blockNumber; // 区块号
```

### 3. Mapper 接口

需要添加方法：
- `insert`: 插入授权记录
- `selectByOwnerId`: 根据所有者ID查询授权列表
- `updateStatus`: 更新授权状态
- `selectByAuthorizedAddress`: 根据被授权地址查询

### 4. Service 接口

需要实现：
- `addAuthorization`: 添加授权
- `getAuthorizations`: 获取用户授权列表
- `revokeAuthorization`: 撤销授权

### 5. Controller 接口

- `POST /health/blockchain/authorization` - 添加授权
- `GET /health/blockchain/authorizations` - 获取授权列表
- `POST /health/blockchain/authorization/revoke` - 撤销授权

---

## 🔄 业务流程

### 授权流程

```
1. 用户在前端输入被授权地址
   ↓
2. 前端调用区块链合约 grantAccess()
   ↓
3. 交易确认后，前端调用后端 API
   ↓
4. 后端保存授权记录到数据库
   ↓
5. 返回成功响应
```

### 撤销流程

```
1. 用户选择要撤销的授权地址
   ↓
2. 前端调用区块链合约 revokeAccess()
   ↓
3. 交易确认后，前端调用后端 API
   ↓
4. 后端更新数据库中的状态为 0（已撤销）
   ↓
5. 返回成功响应
```

---

## ✅ 完成状态

前端已完成：
- ✅ 授权成功后调用数据库API
- ✅ 撤销成功后调用数据库API
- ✅ API接口定义完成

后端待实现：
- [ ] 实体类字段补充
- [ ] Mapper接口实现
- [ ] Service实现
- [ ] Controller实现

